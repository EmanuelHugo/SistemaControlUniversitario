package controlador;

import javax.swing.JFrame;
import modelos.Usuario;
import servicios.AuthService;
import vista.EstiloUI;
import vista.VentanaAdmin;
import vista.VentanaAlumno;
import vista.VentanaDocente;
import vista.VentanaLogin;

public class LoginController {
    private final AuthService authService = new AuthService();

    public void iniciarSesion(VentanaLogin loginView, String username, String password) {
        try {
            Usuario u = authService.autenticar(username, password);
            JFrame destino;
            switch (u.getNombreRol()) {
                case "ADMINISTRADOR":
                    destino = new VentanaAdmin();
                    break;
                case "DOCENTE":
                    destino = new VentanaDocente();
                    break;
                case "ALUMNO":
                    destino = new VentanaAlumno();
                    break;
                default:
                    throw new IllegalStateException("Rol no soportado: " + u.getNombreRol());
            }
            loginView.dispose();
            destino.setVisible(true);
        } catch (Exception ex) {
            EstiloUI.error(loginView, ex.getMessage());
        }
    }

    public void cerrarSesion(JFrame ventanaActual) {
        authService.cerrarSesion();
        ventanaActual.dispose();
        new VentanaLogin().setVisible(true);
    }
}
