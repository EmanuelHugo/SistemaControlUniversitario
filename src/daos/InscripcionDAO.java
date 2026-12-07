package daos;

import conexion.ConexionAcademica;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import modelos.Inscripcion;

public class InscripcionDAO {

    private static final String BASE_SELECT =
        "SELECT i.id_inscripcion, i.id_alumno, a.matricula, " +
        "CONCAT(pa.nombre, ' ', pa.apellido_paterno, ' ', pa.apellido_materno) AS nombre_alumno, " +
        "i.id_asignacion, m.nombre_materia, m.costo, g.clave_grupo, g.semestre, " +
        "CONCAT(pd.nombre, ' ', pd.apellido_paterno, ' ', pd.apellido_materno) AS nombre_docente, " +
        "asig.periodo, i.fecha_inscripcion, i.parcial1, i.parcial2, i.calificacion_final, i.estado " +
        "FROM inscripcion i " +
        "JOIN alumno a ON a.id_alumno = i.id_alumno " +
        "JOIN persona pa ON pa.id_persona = a.id_alumno " +
        "JOIN asignacion asig ON asig.id_asignacion = i.id_asignacion " +
        "JOIN materia m ON m.id_materia = asig.id_materia " +
        "JOIN grupo g ON g.id_grupo = asig.id_grupo " +
        "JOIN docente d ON d.id_docente = asig.id_docente " +
        "JOIN persona pd ON pd.id_persona = d.id_docente ";

    public List<Inscripcion> listarPorAlumno(int idAlumno) throws SQLException {
        List<Inscripcion> lista = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE i.id_alumno = ? AND i.estado <> 'CANCELADO' ORDER BY asig.periodo DESC, m.nombre_materia";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAlumno);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public List<Inscripcion> listarPreinscritasPorAlumnoYPeriodo(int idAlumno, String periodo) throws SQLException {
        List<Inscripcion> lista = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE i.id_alumno = ? AND asig.periodo = ? AND i.estado = 'PREINSCRITO' ORDER BY m.nombre_materia";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAlumno);
            ps.setString(2, periodo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public List<Inscripcion> listarInscritosPorDocente(int idDocente) throws SQLException {
        List<Inscripcion> lista = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE asig.id_docente = ? AND i.estado = 'INSCRITO' ORDER BY g.clave_grupo, m.nombre_materia, pa.apellido_paterno";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idDocente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public void preinscribir(int idAlumno, int idAsignacion) throws SQLException {
        String sqlCupo = "SELECT g.cupo_maximo, " +
                         "(SELECT COUNT(*) FROM inscripcion i WHERE i.id_asignacion = a.id_asignacion AND i.estado <> 'CANCELADO') AS ocupados " +
                         "FROM asignacion a JOIN grupo g ON g.id_grupo = a.id_grupo WHERE a.id_asignacion = ?";
        try (Connection conn = ConexionAcademica.getConnection()) {
            try (PreparedStatement psCupo = conn.prepareStatement(sqlCupo)) {
                psCupo.setInt(1, idAsignacion);
                try (ResultSet rs = psCupo.executeQuery()) {
                    if (rs.next() && rs.getInt("ocupados") >= rs.getInt("cupo_maximo")) {
                        throw new SQLException("El grupo ya alcanzo su cupo maximo.");
                    }
                }
            }
            String sql = "INSERT INTO inscripcion(id_alumno, id_asignacion, estado) VALUES (?, ?, 'PREINSCRITO')";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idAlumno);
                ps.setInt(2, idAsignacion);
                ps.executeUpdate();
            }
        }
    }

    public void eliminarPreinscripcion(int idInscripcion, int idAlumno) throws SQLException {
        String sql = "DELETE FROM inscripcion WHERE id_inscripcion = ? AND id_alumno = ? AND estado = 'PREINSCRITO'";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idInscripcion);
            ps.setInt(2, idAlumno);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("Solo se pueden quitar materias en estado PREINSCRITO.");
            }
        }
    }

    public void actualizarCalificaciones(int idInscripcion, BigDecimal parcial1, BigDecimal parcial2, Integer idDocenteRestriccion) throws SQLException {
        String sql = idDocenteRestriccion != null
            ? "UPDATE inscripcion i JOIN asignacion a ON a.id_asignacion = i.id_asignacion " +
              "SET i.parcial1 = ?, i.parcial2 = ? " +
              "WHERE i.id_inscripcion = ? AND i.estado = 'INSCRITO' AND a.id_docente = ?"
            : "UPDATE inscripcion SET parcial1 = ?, parcial2 = ? WHERE id_inscripcion = ? AND estado = 'INSCRITO'";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (parcial1 != null) ps.setBigDecimal(1, parcial1); else ps.setNull(1, Types.DECIMAL);
            if (parcial2 != null) ps.setBigDecimal(2, parcial2); else ps.setNull(2, Types.DECIMAL);
            ps.setInt(3, idInscripcion);
            if (idDocenteRestriccion != null) ps.setInt(4, idDocenteRestriccion);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se pudo actualizar: verifique que el alumno este INSCRITO (pagado) y pertenezca a su grupo.");
            }
        }
    }

    /**
     * Resumen de alumnos INSCRITOS (con pago completado) vs NO INSCRITOS (sin pago) para un periodo.
     */
    public List<Object[]> listarEstadoInscripcionAlumnos(String periodo) throws SQLException {
        List<Object[]> filas = new ArrayList<>();
        String sql =
            "SELECT a.id_alumno, a.matricula, " +
            "CONCAT(p.nombre, ' ', p.apellido_paterno, ' ', p.apellido_materno) AS nombre_completo, " +
            "c.nombre_carrera, cu.nombre_centro, a.semestre, " +
            "SUM(CASE WHEN i.estado = 'INSCRITO' AND asig.periodo = ? THEN 1 ELSE 0 END) AS materias_pagadas, " +
            "SUM(CASE WHEN i.estado = 'PREINSCRITO' AND asig.periodo = ? THEN 1 ELSE 0 END) AS materias_pendientes, " +
            "COALESCE(SUM(CASE WHEN i.estado = 'PREINSCRITO' AND asig.periodo = ? THEN m.costo ELSE 0 END), 0) AS adeudo_pendiente " +
            "FROM alumno a " +
            "JOIN persona p ON p.id_persona = a.id_alumno " +
            "JOIN carrera c ON c.id_carrera = a.id_carrera " +
            "JOIN centro_universitario cu ON cu.id_centro = c.id_centro " +
            "LEFT JOIN inscripcion i ON i.id_alumno = a.id_alumno " +
            "LEFT JOIN asignacion asig ON asig.id_asignacion = i.id_asignacion " +
            "LEFT JOIN materia m ON m.id_materia = asig.id_materia " +
            "GROUP BY a.id_alumno, a.matricula, nombre_completo, c.nombre_carrera, cu.nombre_centro, a.semestre " +
            "ORDER BY materias_pagadas DESC, a.matricula";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, periodo);
            ps.setString(2, periodo);
            ps.setString(3, periodo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int pagadas = rs.getInt("materias_pagadas");
                    int pendientes = rs.getInt("materias_pendientes");
                    String estatus = (pagadas > 0 && pendientes == 0) ? "INSCRITO" : "NO INSCRITO";
                    filas.add(new Object[]{
                        rs.getInt("id_alumno"),
                        rs.getString("matricula"),
                        rs.getString("nombre_completo"),
                        rs.getString("nombre_carrera"),
                        rs.getString("nombre_centro"),
                        rs.getInt("semestre"),
                        pagadas,
                        pendientes,
                        rs.getBigDecimal("adeudo_pendiente"),
                        estatus
                    });
                }
            }
        }
        return filas;
    }

    public List<Object[]> listarAuditoriaAcademica() throws SQLException {
        List<Object[]> filas = new ArrayList<>();
        String sql = "SELECT id_log, tabla_afectada, accion, id_registro_afectado, usuario_bd, usuario_app, fecha_hora, detalles " +
                     "FROM auditoria_logs ORDER BY id_log DESC LIMIT 100";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                filas.add(new Object[]{
                    rs.getInt("id_log"),
                    rs.getString("tabla_afectada"),
                    rs.getString("accion"),
                    rs.getInt("id_registro_afectado"),
                    rs.getString("usuario_bd"),
                    rs.getString("usuario_app"),
                    rs.getTimestamp("fecha_hora"),
                    rs.getString("detalles")
                });
            }
        }
        return filas;
    }

    private Inscripcion mapear(ResultSet rs) throws SQLException {
        Inscripcion i = new Inscripcion();
        i.setIdInscripcion(rs.getInt("id_inscripcion"));
        i.setIdAlumno(rs.getInt("id_alumno"));
        i.setMatricula(rs.getString("matricula"));
        i.setNombreAlumno(rs.getString("nombre_alumno"));
        i.setIdAsignacion(rs.getInt("id_asignacion"));
        i.setNombreMateria(rs.getString("nombre_materia"));
        i.setCostoMateria(rs.getBigDecimal("costo"));
        i.setClaveGrupo(rs.getString("clave_grupo"));
        i.setSemestre(rs.getInt("semestre"));
        i.setNombreDocente(rs.getString("nombre_docente"));
        i.setPeriodo(rs.getString("periodo"));
        Timestamp ts = rs.getTimestamp("fecha_inscripcion");
        if (ts != null) i.setFechaInscripcion(ts.toLocalDateTime());
        i.setParcial1(rs.getBigDecimal("parcial1"));
        i.setParcial2(rs.getBigDecimal("parcial2"));
        i.setCalificacionFinal(rs.getBigDecimal("calificacion_final"));
        i.setEstado(rs.getString("estado"));
        return i;
    }
}
