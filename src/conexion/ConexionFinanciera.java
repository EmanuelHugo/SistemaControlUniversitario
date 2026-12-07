package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import seguridad.SesionUsuario;

public class ConexionFinanciera {
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("No se encontro el driver MySQL Connector/J", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(
            ConfigDB.getUrlFinanciera(),
            ConfigDB.getUser(),
            ConfigDB.getPassword()
        );
        aplicarUsuarioApp(conn);
        return conn;
    }

    public static void aplicarUsuarioApp(Connection conn) {
        String user = SesionUsuario.getUsernameActivo();
        try (PreparedStatement ps = conn.prepareStatement("SET @usuario_app = ?")) {
            ps.setString(1, user);
            ps.execute();
        } catch (SQLException ignored) {
        }
    }
}
