package daos;

import conexion.ConexionAcademica;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelos.Carrera;

public class CarreraDAO {

    public List<Carrera> listarTodas() throws SQLException {
        List<Carrera> lista = new ArrayList<>();
        String sql = "SELECT c.id_carrera, c.id_centro, cu.nombre_centro, c.nombre_carrera, c.clave_carrera, c.estatus " +
                     "FROM carrera c JOIN centro_universitario cu ON cu.id_centro = c.id_centro " +
                     "ORDER BY c.id_carrera";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Carrera c = new Carrera();
                c.setIdCarrera(rs.getInt("id_carrera"));
                c.setIdCentro(rs.getInt("id_centro"));
                c.setNombreCentro(rs.getString("nombre_centro"));
                c.setNombreCarrera(rs.getString("nombre_carrera"));
                c.setClaveCarrera(rs.getString("clave_carrera"));
                c.setEstatus(rs.getString("estatus"));
                lista.add(c);
            }
        }
        return lista;
    }

    public void insertar(Carrera c) throws SQLException {
        String sql = "INSERT INTO carrera(id_centro, nombre_carrera, clave_carrera, estatus) VALUES (?, ?, ?, 'ACTIVO')";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, c.getIdCentro());
            ps.setString(2, c.getNombreCarrera());
            ps.setString(3, c.getClaveCarrera());
            ps.executeUpdate();
        }
    }

    public void actualizar(Carrera c) throws SQLException {
        String sql = "UPDATE carrera SET id_centro = ?, nombre_carrera = ?, clave_carrera = ? WHERE id_carrera = ?";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, c.getIdCentro());
            ps.setString(2, c.getNombreCarrera());
            ps.setString(3, c.getClaveCarrera());
            ps.setInt(4, c.getIdCarrera());
            ps.executeUpdate();
        }
    }

    public void eliminar(int idCarrera) throws SQLException {
        String sql = "DELETE FROM carrera WHERE id_carrera = ?";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCarrera);
            ps.executeUpdate();
        }
    }
}
