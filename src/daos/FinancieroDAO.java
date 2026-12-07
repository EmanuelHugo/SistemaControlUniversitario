package daos;

import conexion.ConexionFinanciera;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import modelos.Alumno;
import modelos.CentroUniversitario;
import modelos.CuentaCentro;
import modelos.Pago;
import seguridad.SesionUsuario;

public class FinancieroDAO {

    public BigDecimal obtenerSaldoAlumno(int idAlumno) throws SQLException {
        String sql = "SELECT saldo_disponible FROM cuenta_alumno WHERE id_alumno = ?";
        try (Connection conn = ConexionFinanciera.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAlumno);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("saldo_disponible");
                }
            }
        }
        return BigDecimal.ZERO;
    }

    public void recargarSaldoAlumno(int idAlumno, BigDecimal monto) throws SQLException {
        String sql = "{CALL sp_recargar_saldo_alumno(?, ?, ?)}";
        try (Connection conn = ConexionFinanciera.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setInt(1, idAlumno);
            cs.setBigDecimal(2, monto);
            cs.setString(3, SesionUsuario.getUsernameActivo());
            cs.execute();
        }
    }

    public List<Pago> listarPagosPorAlumno(int idAlumno) throws SQLException {
        List<Pago> lista = new ArrayList<>();
        String sql = "SELECT id_pago, id_alumno, id_centro, periodo, cantidad_materias, monto_total, " +
                     "metodo_pago, folio_recibo, estado, fecha_pago " +
                     "FROM pago_colegiatura WHERE id_alumno = ? ORDER BY fecha_pago DESC";
        try (Connection conn = ConexionFinanciera.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAlumno);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearPago(rs));
                }
            }
        }
        enriquecerPagos(lista);
        return lista;
    }

    public List<Pago> listarTodosLosPagos() throws SQLException {
        List<Pago> lista = new ArrayList<>();
        String sql = "SELECT id_pago, id_alumno, id_centro, periodo, cantidad_materias, monto_total, " +
                     "metodo_pago, folio_recibo, estado, fecha_pago " +
                     "FROM pago_colegiatura ORDER BY fecha_pago DESC";
        try (Connection conn = ConexionFinanciera.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearPago(rs));
            }
        }
        enriquecerPagos(lista);
        return lista;
    }

    public List<CuentaCentro> listarCuentasCentro() throws SQLException {
        List<CuentaCentro> lista = new ArrayList<>();
        CentroUniversitarioDAO cuDAO = new CentroUniversitarioDAO();
        String sql = "SELECT cc.id_cuenta_centro, cc.id_centro, cc.nombre_centro_ref, cc.saldo_total, cc.fecha_actualizacion, " +
                     "(SELECT COUNT(*) FROM pago_colegiatura p WHERE p.id_centro = cc.id_centro AND p.estado = 'PAGADO') AS total_pagos " +
                     "FROM cuenta_centro cc ORDER BY cc.id_centro";
        try (Connection conn = ConexionFinanciera.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                CuentaCentro c = new CuentaCentro();
                c.setIdCuentaCentro(rs.getInt("id_cuenta_centro"));
                c.setIdCentro(rs.getInt("id_centro"));
                c.setNombreCentro(rs.getString("nombre_centro_ref"));
                c.setSaldoTotal(rs.getBigDecimal("saldo_total"));
                c.setTotalPagos(rs.getInt("total_pagos"));
                Timestamp ts = rs.getTimestamp("fecha_actualizacion");
                if (ts != null) c.setFechaActualizacion(ts.toLocalDateTime());

                CentroUniversitario cu = cuDAO.buscarPorId(c.getIdCentro());
                if (cu != null) {
                    c.setClaveCentro(cu.getClaveCentro());
                    c.setNombreCentro(cu.getNombreCentro());
                    c.setRutaLogo(cu.getRutaLogo());
                } else {
                    c.setRutaLogo("resources/LogoUAEM.png");
                }
                lista.add(c);
            }
        }
        return lista;
    }

    public CuentaCentro buscarCuentaCentro(int idCentro) throws SQLException {
        for (CuentaCentro cc : listarCuentasCentro()) {
            if (cc.getIdCentro() == idCentro) return cc;
        }
        return null;
    }

    public List<Object[]> listarMovimientosFinancieros() throws SQLException {
        List<Object[]> filas = new ArrayList<>();
        String sql = "SELECT id_movimiento, tipo, id_referencia, monto, saldo_anterior, saldo_nuevo, usuario_app, fecha_hora, detalles " +
                     "FROM movimiento_financiero ORDER BY id_movimiento DESC LIMIT 100";
        try (Connection conn = ConexionFinanciera.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                filas.add(new Object[]{
                    rs.getInt("id_movimiento"),
                    rs.getString("tipo"),
                    rs.getInt("id_referencia"),
                    rs.getBigDecimal("monto"),
                    rs.getBigDecimal("saldo_anterior"),
                    rs.getBigDecimal("saldo_nuevo"),
                    rs.getString("usuario_app"),
                    rs.getTimestamp("fecha_hora"),
                    rs.getString("detalles")
                });
            }
        }
        return filas;
    }

    private Pago mapearPago(ResultSet rs) throws SQLException {
        Pago p = new Pago();
        p.setIdPago(rs.getInt("id_pago"));
        p.setIdAlumno(rs.getInt("id_alumno"));
        p.setIdCentro(rs.getInt("id_centro"));
        p.setPeriodo(rs.getString("periodo"));
        p.setCantidadMaterias(rs.getInt("cantidad_materias"));
        p.setMontoTotal(rs.getBigDecimal("monto_total"));
        p.setMetodoPago(rs.getString("metodo_pago"));
        p.setFolioRecibo(rs.getString("folio_recibo"));
        p.setEstado(rs.getString("estado"));
        Timestamp ts = rs.getTimestamp("fecha_pago");
        if (ts != null) p.setFechaPago(ts.toLocalDateTime());
        return p;
    }

    private void enriquecerPagos(List<Pago> lista) throws SQLException {
        AlumnoDAO alumnoDAO = new AlumnoDAO();
        CentroUniversitarioDAO cuDAO = new CentroUniversitarioDAO();
        for (Pago p : lista) {
            Alumno a = alumnoDAO.buscarPorId(p.getIdAlumno());
            if (a != null) {
                p.setMatriculaAlumno(a.getMatricula());
                p.setNombreAlumno(a.getNombreCompleto());
            }
            CentroUniversitario cu = cuDAO.buscarPorId(p.getIdCentro());
            if (cu != null) {
                p.setNombreCentro(cu.getNombreCentro());
                p.setRutaLogoCentro(cu.getRutaLogo());
            }
        }
    }
}
