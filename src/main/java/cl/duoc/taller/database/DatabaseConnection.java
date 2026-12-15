package cl.duoc.taller.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Punto único de creación de conexiones JDBC a MySQL.
 */
public final class DatabaseConnection {

    private static final String ARCHIVO = "/config.properties";
    private static final Properties props = new Properties();
    private static String errorConfiguracion;

    static {
        try (InputStream input = DatabaseConnection.class.getResourceAsStream(ARCHIVO)) {
            if (input == null) {
                errorConfiguracion = "No se encontró config.properties. Copia config.example.properties "
                        + "como config.properties y completa tus datos de MySQL.";
            } else {
                props.load(input);
            }
        } catch (IOException e) {
            errorConfiguracion = "Error al leer config.properties: " + e.getMessage();
        }
    }

    private DatabaseConnection() {
    }

    /**
     * Abre una conexión nueva. Quien la pide debe cerrarla (try-with-resources).
     */
    public static Connection getConnection() throws SQLException {
        if (errorConfiguracion != null) {
            throw new SQLException(errorConfiguracion);
        }
        String url = props.getProperty("db.url", "").trim();
        String usuario = props.getProperty("db.user", "").trim();
        String clave = props.getProperty("db.password", "");
        if (!url.startsWith("jdbc:mysql:")) {
            throw new SQLException("db.url debe comenzar con jdbc:mysql:// en config.properties.");
        }
        if (usuario.isEmpty()) {
            throw new SQLException("Configura db.user en config.properties.");
        }
        return DriverManager.getConnection(url, usuario, clave);
    }

    /** @return texto corto para mostrar en la barra de estado. */
    public static String describir() {
        String url = props.getProperty("db.url", "sin configurar");
        int parametros = url.indexOf('?');
        return "Motor: MySQL · " + (parametros > 0 ? url.substring(0, parametros) : url);
    }
}
