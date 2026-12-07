package seguridad;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

public class PasswordUtil {

    public static String generarSalt() {
        byte[] bytes = new byte[12];
        new SecureRandom().nextBytes(bytes);
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    public static String hashSha256(String salt, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            String combinado = salt + password;
            byte[] hash = md.digest(combinado.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 no disponible", e);
        }
    }

    public static boolean verificar(String passwordPlano, String salt, String hashEsperado) {
        if (passwordPlano == null || salt == null || hashEsperado == null) {
            return false;
        }
        return hashSha256(salt, passwordPlano).equalsIgnoreCase(hashEsperado);
    }
}
