package servicios;

import daos.UsuarioDAO;
import modelos.Usuario;
import seguridad.PasswordUtil;
import seguridad.SesionUsuario;

public class AuthService {
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public Usuario autenticar(String username, String passwordPlano) throws Exception {
        if (username == null || username.isBlank() || passwordPlano == null || passwordPlano.isBlank()) {
            throw new IllegalArgumentException("Ingrese usuario y contrasena.");
        }
        Usuario u = usuarioDAO.buscarPorUsername(username.trim());
        if (u == null) {
            throw new SecurityException("Usuario o contrasena incorrectos.");
        }
        if (!u.isActivo()) {
            throw new SecurityException("La cuenta esta inactiva. Contacte al administrador.");
        }
        if (!PasswordUtil.verificar(passwordPlano, u.getSalt(), u.getPasswordHash())) {
            throw new SecurityException("Usuario o contrasena incorrectos.");
        }
        SesionUsuario.iniciarSesion(u);
        return u;
    }

    public void cerrarSesion() {
        SesionUsuario.cerrarSesion();
    }
}
