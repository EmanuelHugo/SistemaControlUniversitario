package conexion;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class ConfigDB {
    private static final Properties props = new Properties();

    static {
        try (FileInputStream fis = new FileInputStream("config.properties")) {
            props.load(fis);
        } catch (IOException e) {
            // Valores por defecto si no se encuentra config.properties
            props.setProperty("db.host", "localhost");
            props.setProperty("db.port", "3306");
            props.setProperty("db.academica", "bd_academica");
            props.setProperty("db.financiera", "bd_financiera");
            props.setProperty("db.user", "univ_app");
            props.setProperty("db.password", "UnivApp2026!");
            props.setProperty("periodo.actual", "2026-A");
        }
    }

    public static String getHost() {
        return props.getProperty("db.host", "localhost").trim();
    }

    public static int getPort() {
        return Integer.parseInt(props.getProperty("db.port", "3306").trim());
    }

    public static String getDbAcademica() {
        return props.getProperty("db.academica", "bd_academica").trim();
    }

    public static String getDbFinanciera() {
        return props.getProperty("db.financiera", "bd_financiera").trim();
    }

    public static String getUser() {
        return props.getProperty("db.user", "univ_app").trim();
    }

    public static String getPassword() {
        return props.getProperty("db.password", "UnivApp2026!").trim();
    }

    public static String getPeriodoActual() {
        return props.getProperty("periodo.actual", "2026-A").trim();
    }

    public static String getUrlAcademica() {
        return String.format(
            "jdbc:mysql://%s:%d/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Mexico_City",
            getHost(), getPort(), getDbAcademica()
        );
    }

    public static String getUrlFinanciera() {
        return String.format(
            "jdbc:mysql://%s:%d/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Mexico_City",
            getHost(), getPort(), getDbFinanciera()
        );
    }
}
