package daos;

import conexion.ConexionAcademica;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelos.Materia;

public class MateriaDAO {

    public List<Materia> listarTodas() throws SQLException {
        List<Materia> lista = new ArrayList<>();
        String sql = "SELECT m.id_materia, m.id_carrera, c.nombre_carrera, m.nombre_materia, " +
                     "m.creditos, m.semestre_sugerido, m.costo, m.estatus " +
                     "FROM materia m JOIN carrera c ON c.id_carrera = m.id_carrera " +
                     "ORDER BY m.id_materia";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Materia m = new Materia();
                m.setIdMateria(rs.getInt("id_materia"));
                m.setIdCarrera(rs.getInt("id_carrera"));
                m.setNombreCarrera(rs.getString("nombre_carrera"));
                m.setNombreMateria(rs.getString("nombre_materia"));
                m.setCreditos(rs.getInt("creditos"));
                m.setSemestreSugerido(rs.getInt("semestre_sugerido"));
                m.setCosto(rs.getBigDecimal("costo"));
                m.setEstatus(rs.getString("estatus"));
                lista.add(m);
            }
        }
        return lista;
    }

    public void insertar(Materia m) throws SQLException {
        String sql = "INSERT INTO materia(id_carrera, nombre_materia, creditos, semestre_sugerido, costo, estatus) " +
                     "VALUES (?, ?, ?, ?, ?, 'ACTIVO')";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, m.getIdCarrera());
            ps.setString(2, m.getNombreMateria());
            ps.setInt(3, m.getCreditos());
            ps.setInt(4, m.getSemestreSugerido());
            ps.setBigDecimal(5, m.getCosto());
            ps.executeUpdate();
        }
    }

    public void actualizar(Materia m) throws SQLException {
        String sql = "UPDATE materia SET id_carrera = ?, nombre_materia = ?, creditos = ?, semestre_sugerido = ?, costo = ? " +
                     "WHERE id_materia = ?";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, m.getIdCarrera());
            ps.setString(2, m.getNombreMateria());
            ps.setInt(3, m.getCreditos());
            ps.setInt(4, m.getSemestreSugerido());
            ps.setBigDecimal(5, m.getCosto());
            ps.setInt(6, m.getIdMateria());
            ps.executeUpdate();
        }
    }

    public void eliminar(int idMateria) throws SQLException {
        String sql = "DELETE FROM materia WHERE id_materia = ?";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMateria);
            ps.executeUpdate();
        }
    }
}
