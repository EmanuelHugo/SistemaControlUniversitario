package conexion;

import com.mysql.cj.jdbc.MysqlXADataSource;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.util.UUID;
import javax.sql.XAConnection;
import javax.transaction.xa.XAResource;
import javax.transaction.xa.Xid;

/**
 * Coordinador de Transacciones Distribuidas (Two-Phase Commit / XA)
 * entre bd_academica y bd_financiera en MySQL.
 */
public class TransaccionXAManager {

    @FunctionalInterface
    public interface AccionDistribuida<T> {
        T ejecutar(Connection connAcademica, Connection connFinanciera, StringBuilder log) throws Exception;
    }

    public static class ResultadoXA<T> {
        public final boolean exito;
        public final T datos;
        public final String mensaje;
        public final String logFases;

        public ResultadoXA(boolean exito, T datos, String mensaje, String logFases) {
            this.exito = exito;
            this.datos = datos;
            this.mensaje = mensaje;
            this.logFases = logFases;
        }
    }

    private static class SimpleXid implements Xid {
        private final int formatId = 1;
        private final byte[] gtrid;
        private final byte[] bqual;

        SimpleXid(String globalId, String branchId) {
            this.gtrid = globalId.getBytes(StandardCharsets.UTF_8);
            this.bqual = branchId.getBytes(StandardCharsets.UTF_8);
        }

        @Override public int getFormatId() { return formatId; }
        @Override public byte[] getGlobalTransactionId() { return gtrid; }
        @Override public byte[] getBranchQualifier() { return bqual; }
    }

    private static MysqlXADataSource crearDataSource(String url) {
        MysqlXADataSource ds = new MysqlXADataSource();
        ds.setUrl(url);
        ds.setUser(ConfigDB.getUser());
        ds.setPassword(ConfigDB.getPassword());
        return ds;
    }

    public static <T> ResultadoXA<T> ejecutar2PC(AccionDistribuida<T> accion, boolean simularFalloFase2) {
        StringBuilder log = new StringBuilder();
        String gtrid = "TX-" + UUID.randomUUID().toString().substring(0, 12);
        Xid xidAcad = new SimpleXid(gtrid, "BD_ACADEMICA");
        Xid xidFin  = new SimpleXid(gtrid, "BD_FINANCIERA");

        XAConnection xaConnAcad = null;
        XAConnection xaConnFin  = null;
        Connection connAcad = null;
        Connection connFin  = null;
        XAResource xaResAcad = null;
        XAResource xaResFin  = null;
        boolean startedAcad = false;
        boolean startedFin  = false;
        boolean endedAcad   = false;
        boolean endedFin    = false;

        try {
            log.append("[2PC] Iniciando transaccion distribuida global: ").append(gtrid).append("\n");

            xaConnAcad = crearDataSource(ConfigDB.getUrlAcademica()).getXAConnection();
            xaConnFin  = crearDataSource(ConfigDB.getUrlFinanciera()).getXAConnection();
            connAcad   = xaConnAcad.getConnection();
            connFin    = xaConnFin.getConnection();

            ConexionAcademica.aplicarUsuarioApp(connAcad);
            ConexionFinanciera.aplicarUsuarioApp(connFin);

            xaResAcad = xaConnAcad.getXAResource();
            xaResFin  = xaConnFin.getXAResource();

            log.append("[FASE 1 - XA START] Rama bd_academica y rama bd_financiera\n");
            xaResAcad.start(xidAcad, XAResource.TMNOFLAGS);
            startedAcad = true;
            xaResFin.start(xidFin, XAResource.TMNOFLAGS);
            startedFin = true;

            T resultado = accion.ejecutar(connAcad, connFin, log);

            log.append("[FASE 1 - XA END] Cerrando trabajo en ambas ramas\n");
            xaResAcad.end(xidAcad, XAResource.TMSUCCESS);
            endedAcad = true;
            xaResFin.end(xidFin, XAResource.TMSUCCESS);
            endedFin = true;

            log.append("[FASE 1 - XA PREPARE] Solicitando voto de confirmacion (2PC)\n");
            int votoFin  = xaResFin.prepare(xidFin);
            log.append("  -> bd_financiera voto: ").append(votoFin == XAResource.XA_OK ? "XA_OK" : "XA_RDONLY").append("\n");
            int votoAcad = xaResAcad.prepare(xidAcad);
            log.append("  -> bd_academica voto: ").append(votoAcad == XAResource.XA_OK ? "XA_OK" : "XA_RDONLY").append("\n");

            if (simularFalloFase2) {
                throw new IllegalStateException("Fallo simulado antes de XA COMMIT para demostrar ROLLBACK distribuido.");
            }

            log.append("[FASE 2 - XA COMMIT] Confirmando atomicamente en ambas bases de datos\n");
            if (votoFin == XAResource.XA_OK) {
                xaResFin.commit(xidFin, false);
            }
            if (votoAcad == XAResource.XA_OK) {
                xaResAcad.commit(xidAcad, false);
            }
            log.append("[2PC COMPLETADO] Commit distribuido exitoso.\n");

            return new ResultadoXA<>(true, resultado, "Transaccion distribuida completada exitosamente.", log.toString());

        } catch (Exception ex) {
            log.append("[ERROR] ").append(ex.getMessage()).append("\n");
            log.append("[FASE 2 - XA ROLLBACK] Revirtiendo ambas bases de datos...\n");
            try {
                if (startedFin && !endedFin && xaResFin != null) {
                    xaResFin.end(xidFin, XAResource.TMFAIL);
                }
                if (startedAcad && !endedAcad && xaResAcad != null) {
                    xaResAcad.end(xidAcad, XAResource.TMFAIL);
                }
            } catch (Exception ignored) {}
            try {
                if (startedFin && xaResFin != null) {
                    xaResFin.rollback(xidFin);
                    log.append("  -> bd_financiera: ROLLBACK OK\n");
                }
            } catch (Exception e2) {
                log.append("  -> bd_financiera rollback aviso: ").append(e2.getMessage()).append("\n");
            }
            try {
                if (startedAcad && xaResAcad != null) {
                    xaResAcad.rollback(xidAcad);
                    log.append("  -> bd_academica: ROLLBACK OK\n");
                }
            } catch (Exception e2) {
                log.append("  -> bd_academica rollback aviso: ").append(e2.getMessage()).append("\n");
            }
            return new ResultadoXA<>(false, null, ex.getMessage(), log.toString());
        } finally {
            try { if (connAcad != null) connAcad.close(); } catch (Exception ignored) {}
            try { if (connFin != null) connFin.close(); } catch (Exception ignored) {}
            try { if (xaConnAcad != null) xaConnAcad.close(); } catch (Exception ignored) {}
            try { if (xaConnFin != null) xaConnFin.close(); } catch (Exception ignored) {}
        }
    }
}
