package daos;

import conexion.ConexionAcademica;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import modelos.Usuario;

public class UsuarioDAO {

    public Usuario buscarPorUsername(String username) throws SQLException {
        String sql = "SELECT u.id_usuario, u.id_persona, u.id_rol, r.nombre_rol, u.username, " +
                     "u.password_hash, u.salt, u.activo, " +
                     "CONCAT(p.nombre, ' ', p.apellido_paterno, ' ', p.apellido_materno) AS nombre_completo " +
                     "FROM usuario u " +
                     "JOIN rol r ON r.id_rol = u.id_rol " +
                     "JOIN persona p ON p.id_persona = u.id_persona " +
                     "WHERE u.username = ?";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario u = new Usuario();
                    u.setIdUsuario(rs.getInt("id_usuario"));
                    u.setIdPersona(rs.getInt("id_persona"));
                    u.setIdRol(rs.getInt("id_rol"));
                    u.setNombreRol(rs.getString("nombre_rol"));
                    u.setUsername(rs.getString("username"));
                    u.setPasswordHash(rs.getString("password_hash"));
                    u.setSalt(rs.getString("salt"));
                    u.setActivo(rs.getInt("activo") == 1);
                    u.setNombreCompleto(rs.getString("nombre_completo"));
                    return u;
                }
            }
        }
        return null;
    }
}
