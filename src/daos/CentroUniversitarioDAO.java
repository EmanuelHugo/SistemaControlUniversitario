package daos;

import conexion.ConexionAcademica;
import conexion.ConexionFinanciera;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import modelos.CentroUniversitario;

public class CentroUniversitarioDAO {

    public List<CentroUniversitario> listarTodos() throws SQLException {
        List<CentroUniversitario> lista = new ArrayList<>();
        String sql = "SELECT id_centro, nombre_centro, clave_centro, ruta_logo, direccion, estatus " +
                     "FROM centro_universitario ORDER BY id_centro";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new CentroUniversitario(
                    rs.getInt("id_centro"),
                    rs.getString("nombre_centro"),
                    rs.getString("clave_centro"),
                    rs.getString("ruta_logo"),
                    rs.getString("direccion"),
                    rs.getString("estatus")
                ));
            }
        }
        return lista;
    }

    public CentroUniversitario buscarPorId(int idCentro) throws SQLException {
        String sql = "SELECT id_centro, nombre_centro, clave_centro, ruta_logo, direccion, estatus " +
                     "FROM centro_universitario WHERE id_centro = ?";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCentro);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new CentroUniversitario(
                        rs.getInt("id_centro"),
                        rs.getString("nombre_centro"),
                        rs.getString("clave_centro"),
                        rs.getString("ruta_logo"),
                        rs.getString("direccion"),
                        rs.getString("estatus")
                    );
                }
            }
        }
        return null;
    }

    public int insertar(CentroUniversitario c) throws SQLException {
        String sql = "INSERT INTO centro_universitario(nombre_centro, clave_centro, ruta_logo, direccion, estatus) " +
                     "VALUES (?, ?, ?, ?, 'ACTIVO')";
        int idGenerado;
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNombreCentro());
            ps.setString(2, c.getClaveCentro());
            ps.setString(3, (c.getRutaLogo() == null || c.getRutaLogo().isBlank())
                    ? "resources/LogoUAEM.png" : c.getRutaLogo());
            ps.setString(4, c.getDireccion());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                idGenerado = rs.getInt(1);
            }
        }
        // Inicializar su cuenta general en bd_financiera
        String sqlCuenta = "INSERT IGNORE INTO cuenta_centro(id_centro, nombre_centro_ref, saldo_total) VALUES (?, ?, 0.00)";
        try (Connection connFin = ConexionFinanciera.getConnection();
             PreparedStatement psFin = connFin.prepareStatement(sqlCuenta)) {
            psFin.setInt(1, idGenerado);
            psFin.setString(2, c.getNombreCentro());
            psFin.executeUpdate();
        }
        return idGenerado;
    }

    public void actualizar(CentroUniversitario c) throws SQLException {
        String sql = "UPDATE centro_universitario SET nombre_centro = ?, clave_centro = ?, ruta_logo = ?, direccion = ? " +
                     "WHERE id_centro = ?";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNombreCentro());
            ps.setString(2, c.getClaveCentro());
            ps.setString(3, c.getRutaLogo());
            ps.setString(4, c.getDireccion());
            ps.setInt(5, c.getIdCentro());
            ps.executeUpdate();
        }
        String sqlFin = "UPDATE cuenta_centro SET nombre_centro_ref = ? WHERE id_centro = ?";
        try (Connection connFin = ConexionFinanciera.getConnection();
             PreparedStatement psFin = connFin.prepareStatement(sqlFin)) {
            psFin.setString(1, c.getNombreCentro());
            psFin.setInt(2, c.getIdCentro());
            psFin.executeUpdate();
        }
    }

    public void eliminar(int idCentro) throws SQLException {
        String sql = "DELETE FROM centro_universitario WHERE id_centro = ?";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCentro);
            ps.executeUpdate();
        }
    }
}
