package seguridad;

import modelos.Usuario;

public class SesionUsuario {
    private static Usuario usuarioActual;

    public static void iniciarSesion(Usuario usuario) {
        usuarioActual = usuario;
    }

    public static void cerrarSesion() {
        usuarioActual = null;
    }

    public static Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public static boolean estaAutenticado() {
        return usuarioActual != null;
    }

    public static String getUsernameActivo() {
        return usuarioActual != null ? usuarioActual.getUsername() : "sistema";
    }

    public static String getRolActivo() {
        return usuarioActual != null ? usuarioActual.getNombreRol() : "";
    }

    public static int getIdPersonaActiva() {
        return usuarioActual != null ? usuarioActual.getIdPersona() : -1;
    }

    public static boolean esAdmin() {
        return "ADMINISTRADOR".equals(getRolActivo());
    }

    public static boolean esDocente() {
        return "DOCENTE".equals(getRolActivo());
    }

    public static boolean esAlumno() {
        return "ALUMNO".equals(getRolActivo());
    }
}
