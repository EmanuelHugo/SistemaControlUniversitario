package servicios;

import conexion.TransaccionXAManager;
import conexion.TransaccionXAManager.ResultadoXA;
import daos.AlumnoDAO;
import daos.InscripcionDAO;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import modelos.Alumno;
import modelos.Inscripcion;
import modelos.Pago;
import seguridad.SesionUsuario;

/**
 * Servicio de Pagos Distribuidos (2PC / XA entre bd_academica y bd_financiera).
 * Regla de negocio: UNICAMENTE el rol ALUMNO puede pagar su propia inscripcion.
 */
public class PagoDistribuidoService {

    private final AlumnoDAO alumnoDAO = new AlumnoDAO();
    private final InscripcionDAO inscripcionDAO = new InscripcionDAO();

    public static class ResumenPreinscripcion {
        public final int cantidadMaterias;
        public final BigDecimal montoTotal;
        public final BigDecimal saldoDisponible;
        public final boolean saldoSuficiente;
        public final List<Inscripcion> materiasPendientes;

        public ResumenPreinscripcion(int cantidadMaterias, BigDecimal montoTotal,
                                     BigDecimal saldoDisponible, List<Inscripcion> materiasPendientes) {
            this.cantidadMaterias = cantidadMaterias;
            this.montoTotal = montoTotal;
            this.saldoDisponible = saldoDisponible;
            this.saldoSuficiente = saldoDisponible.compareTo(montoTotal) >= 0 && cantidadMaterias > 0;
            this.materiasPendientes = materiasPendientes;
        }
    }

    public ResumenPreinscripcion obtenerResumenPago(int idAlumno, String periodo) throws Exception {
        validarAccesoAlumnoPropio(idAlumno);
        Alumno alumno = alumnoDAO.buscarPorId(idAlumno);
        if (alumno == null) {
            throw new IllegalArgumentException("No se encontro el alumno.");
        }
        List<Inscripcion> pendientes = inscripcionDAO.listarPreinscritasPorAlumnoYPeriodo(idAlumno, periodo);
        BigDecimal total = BigDecimal.ZERO;
        for (Inscripcion i : pendientes) {
            total = total.add(i.getCostoMateria());
        }
        return new ResumenPreinscripcion(pendientes.size(), total, alumno.getSaldoDisponible(), pendientes);
    }

    public ResultadoXA<Pago> pagarInscripcionSemestral(int idAlumno, String periodo, String metodoPago, boolean simularFalloFase2) {
        try {
            validarAccesoAlumnoPropio(idAlumno);
        } catch (SecurityException se) {
            return new ResultadoXA<>(false, null, se.getMessage(), "[SEGURIDAD] " + se.getMessage());
        }

        final Alumno alumno;
        final List<Inscripcion> pendientes;
        try {
            alumno = alumnoDAO.buscarPorId(idAlumno);
            if (alumno == null) {
                return new ResultadoXA<>(false, null, "Alumno no encontrado.", "");
            }
            pendientes = inscripcionDAO.listarPreinscritasPorAlumnoYPeriodo(idAlumno, periodo);
            if (pendientes.isEmpty()) {
                return new ResultadoXA<>(false, null,
                    "No tienes materias preinscritas pendientes de pago en el periodo " + periodo + ".", "");
            }
        } catch (Exception e) {
            return new ResultadoXA<>(false, null, "Error consultando preinscripciones: " + e.getMessage(), "");
        }

        BigDecimal montoCalculado = BigDecimal.ZERO;
        for (Inscripcion i : pendientes) {
            montoCalculado = montoCalculado.add(i.getCostoMateria());
        }
        final int cantidadMaterias = pendientes.size();
        final BigDecimal montoTotal = montoCalculado;
        final String folio = "REC-" + periodo.replace("-", "") + "-" +
                             UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        return TransaccionXAManager.ejecutar2PC((connAcad, connFin, log) -> {
            log.append("  [bd_financiera] Bloqueando cuenta_alumno (id=").append(idAlumno).append(") FOR UPDATE\n");
            BigDecimal saldoActual;
            String sqlSaldo = "SELECT saldo_disponible FROM cuenta_alumno WHERE id_alumno = ? FOR UPDATE";
            try (PreparedStatement ps = connFin.prepareStatement(sqlSaldo)) {
                ps.setInt(1, idAlumno);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalStateException("El alumno no tiene cuenta financiera registrada.");
                    }
                    saldoActual = rs.getBigDecimal("saldo_disponible");
                }
            }

            log.append("  [bd_financiera] Saldo disponible: $").append(saldoActual)
               .append(" | Total a pagar (").append(cantidadMaterias).append(" materias): $").append(montoTotal).append("\n");

            if (saldoActual.compareTo(montoTotal) < 0) {
                BigDecimal faltante = montoTotal.subtract(saldoActual);
                throw new IllegalStateException(
                    "Saldo insuficiente. Disponible: $" + saldoActual +
                    ", Requerido: $" + montoTotal + " (Faltan $" + faltante + ")."
                );
            }

            BigDecimal nuevoSaldoAlumno = saldoActual.subtract(montoTotal);
            try (PreparedStatement ps = connFin.prepareStatement(
                    "UPDATE cuenta_alumno SET saldo_disponible = ? WHERE id_alumno = ?")) {
                ps.setBigDecimal(1, nuevoSaldoAlumno);
                ps.setInt(2, idAlumno);
                ps.executeUpdate();
            }
            log.append("  [bd_financiera] Descontado saldo alumno -> nuevo saldo: $").append(nuevoSaldoAlumno).append("\n");

            // Abonar a cuenta general del Centro Universitario
            BigDecimal saldoCentroAnt;
            try (PreparedStatement ps = connFin.prepareStatement(
                    "SELECT saldo_total FROM cuenta_centro WHERE id_centro = ? FOR UPDATE")) {
                ps.setInt(1, alumno.getIdCentro());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalStateException("El Centro Universitario no tiene cuenta general registrada.");
                    }
                    saldoCentroAnt = rs.getBigDecimal("saldo_total");
                }
            }
            BigDecimal saldoCentroNvo = saldoCentroAnt.add(montoTotal);
            try (PreparedStatement ps = connFin.prepareStatement(
                    "UPDATE cuenta_centro SET saldo_total = ? WHERE id_centro = ?")) {
                ps.setBigDecimal(1, saldoCentroNvo);
                ps.setInt(2, alumno.getIdCentro());
                ps.executeUpdate();
            }
            try (PreparedStatement ps = connFin.prepareStatement(
                    "INSERT INTO movimiento_financiero(tipo, id_referencia, monto, saldo_anterior, saldo_nuevo, usuario_bd, usuario_app, detalles) " +
                    "VALUES ('ABONO_CENTRO', ?, ?, ?, ?, CURRENT_USER(), ?, ?)")) {
                ps.setInt(1, alumno.getIdCentro());
                ps.setBigDecimal(2, montoTotal);
                ps.setBigDecimal(3, saldoCentroAnt);
                ps.setBigDecimal(4, saldoCentroNvo);
                ps.setString(5, SesionUsuario.getUsernameActivo());
                ps.setString(6, "Abono por pago folio=" + folio + " alumno=" + alumno.getMatricula());
                ps.executeUpdate();
            }
            log.append("  [bd_financiera] Abonado a capital de ").append(alumno.getNombreCentro())
               .append(" -> nuevo capital: $").append(saldoCentroNvo).append("\n");

            int idPagoGenerado;
            String sqlPago = "INSERT INTO pago_colegiatura(id_alumno, id_centro, periodo, cantidad_materias, monto_total, metodo_pago, folio_recibo, estado) " +
                             "VALUES (?, ?, ?, ?, ?, ?, ?, 'PAGADO')";
            try (PreparedStatement ps = connFin.prepareStatement(sqlPago, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, idAlumno);
                ps.setInt(2, alumno.getIdCentro());
                ps.setString(3, periodo);
                ps.setInt(4, cantidadMaterias);
                ps.setBigDecimal(5, montoTotal);
                ps.setString(6, metodoPago);
                ps.setString(7, folio);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    idPagoGenerado = rs.getInt(1);
                }
            }
            log.append("  [bd_financiera] Registrado pago_colegiatura id=").append(idPagoGenerado)
               .append(" folio=").append(folio).append("\n");

            // Rama 2: Actualizar estado en bd_academica
            String sqlUpdInsc =
                "UPDATE inscripcion i " +
                "JOIN asignacion a ON a.id_asignacion = i.id_asignacion " +
                "SET i.estado = 'INSCRITO' " +
                "WHERE i.id_alumno = ? AND a.periodo = ? AND i.estado = 'PREINSCRITO'";
            int actualizadas;
            try (PreparedStatement ps = connAcad.prepareStatement(sqlUpdInsc)) {
                ps.setInt(1, idAlumno);
                ps.setString(2, periodo);
                actualizadas = ps.executeUpdate();
            }
            if (actualizadas != cantidadMaterias) {
                throw new IllegalStateException("Inconsistencia al confirmar inscripciones en bd_academica.");
            }
            log.append("  [bd_academica] Actualizadas ").append(actualizadas)
               .append(" materias de PREINSCRITO -> INSCRITO\n");

            Pago pago = new Pago();
            pago.setIdPago(idPagoGenerado);
            pago.setIdAlumno(idAlumno);
            pago.setMatriculaAlumno(alumno.getMatricula());
            pago.setNombreAlumno(alumno.getNombreCompleto());
            pago.setIdCentro(alumno.getIdCentro());
            pago.setNombreCentro(alumno.getNombreCentro());
            pago.setRutaLogoCentro(alumno.getRutaLogoCentro());
            pago.setPeriodo(periodo);
            pago.setCantidadMaterias(cantidadMaterias);
            pago.setMontoTotal(montoTotal);
            pago.setMetodoPago(metodoPago);
            pago.setFolioRecibo(folio);
            pago.setEstado("PAGADO");
            pago.setFechaPago(LocalDateTime.now());
            return pago;
        }, simularFalloFase2);
    }

    private void validarAccesoAlumnoPropio(int idAlumno) {
        if (!SesionUsuario.esAlumno()) {
            throw new SecurityException("Acceso denegado: unicamente los ALUMNOS pueden pagar su inscripcion.");
        }
        if (SesionUsuario.getIdPersonaActiva() != idAlumno) {
            throw new SecurityException("Acceso denegado: solo puedes operar sobre tu propia inscripcion.");
        }
    }

    public static String formatearFecha(LocalDateTime dt) {
        if (dt == null) return "-";
        return dt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
    }
}
