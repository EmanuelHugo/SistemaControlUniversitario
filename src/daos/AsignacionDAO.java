package daos;

import conexion.ConexionAcademica;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelos.Asignacion;

public class AsignacionDAO {

    private static final String BASE_SELECT =
        "SELECT asig.id_asignacion, asig.id_docente, " +
        "CONCAT(pd.nombre, ' ', pd.apellido_paterno, ' ', pd.apellido_materno) AS nombre_docente, " +
        "asig.id_materia, m.nombre_materia, m.costo, " +
        "asig.id_grupo, g.clave_grupo, g.semestre, g.cupo_maximo, " +
        "c.id_carrera, c.nombre_carrera, asig.periodo, " +
        "(SELECT COUNT(*) FROM inscripcion i WHERE i.id_asignacion = asig.id_asignacion AND i.estado <> 'CANCELADO') AS inscritos_actuales " +
        "FROM asignacion asig " +
        "JOIN docente d ON d.id_docente = asig.id_docente " +
        "JOIN persona pd ON pd.id_persona = d.id_docente " +
        "JOIN materia m ON m.id_materia = asig.id_materia " +
        "JOIN grupo g ON g.id_grupo = asig.id_grupo " +
        "JOIN carrera c ON c.id_carrera = g.id_carrera ";

    public List<Asignacion> listarTodas() throws SQLException {
        List<Asignacion> lista = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY asig.periodo DESC, asig.id_asignacion";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public List<Asignacion> listarPorDocente(int idDocente) throws SQLException {
        List<Asignacion> lista = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE asig.id_docente = ? ORDER BY asig.periodo DESC, g.clave_grupo";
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

    public List<Asignacion> listarDisponiblesParaAlumno(int idAlumno, int idCarrera, String periodo) throws SQLException {
        List<Asignacion> lista = new ArrayList<>();
        String sql = BASE_SELECT +
                     "WHERE g.id_carrera = ? AND asig.periodo = ? " +
                     "AND asig.id_asignacion NOT IN (" +
                     "  SELECT id_asignacion FROM inscripcion WHERE id_alumno = ? AND estado <> 'CANCELADO'" +
                     ") ORDER BY m.nombre_materia";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCarrera);
            ps.setString(2, periodo);
            ps.setInt(3, idAlumno);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public void insertar(int idDocente, int idMateria, int idGrupo, String periodo) throws SQLException {
        String sql = "INSERT INTO asignacion(id_docente, id_materia, id_grupo, periodo) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idDocente);
            ps.setInt(2, idMateria);
            ps.setInt(3, idGrupo);
            ps.setString(4, periodo);
            ps.executeUpdate();
        }
    }

    public void eliminar(int idAsignacion) throws SQLException {
        String sql = "DELETE FROM asignacion WHERE id_asignacion = ?";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAsignacion);
            ps.executeUpdate();
        }
    }

    private Asignacion mapear(ResultSet rs) throws SQLException {
        Asignacion a = new Asignacion();
        a.setIdAsignacion(rs.getInt("id_asignacion"));
        a.setIdDocente(rs.getInt("id_docente"));
        a.setNombreDocente(rs.getString("nombre_docente"));
        a.setIdMateria(rs.getInt("id_materia"));
        a.setNombreMateria(rs.getString("nombre_materia"));
        a.setCostoMateria(rs.getBigDecimal("costo"));
        a.setIdGrupo(rs.getInt("id_grupo"));
        a.setClaveGrupo(rs.getString("clave_grupo"));
        a.setSemestre(rs.getInt("semestre"));
        a.setIdCarrera(rs.getInt("id_carrera"));
        a.setNombreCarrera(rs.getString("nombre_carrera"));
        a.setPeriodo(rs.getString("periodo"));
        a.setInscritosActuales(rs.getInt("inscritos_actuales"));
        a.setCupoMaximo(rs.getInt("cupo_maximo"));
        return a;
    }
}
