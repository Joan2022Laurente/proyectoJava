package dao;

import util.LoggerUtil;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * PRINCIPIO: S (Single Responsibility) — Solo gestiona la conexión a la base de
 * datos. PRINCIPIO: MVC — Capa DAO; única responsable de la conectividad con
 * PostgreSQL.
 *
 * Lee la configuración desde database.properties y provee conexiones JDBC.
 * Registra con Logback cada conexión exitosa y cada error.
 */
public class ConexionDB {

    // -------------------------------------------------------
    // Constantes y estado del driver
    // -------------------------------------------------------
    private static final String PROPERTIES_FILE = "/database.properties";

    private static String url;
    private static String user;
    private static String password;

    // Bloque estático: carga propiedades y registra el driver una sola vez
    static {
        cargarPropiedades();
    }

    // Constructor privado: clase de utilidad estática
    private ConexionDB() {
    }

    // -------------------------------------------------------
    // Carga de propiedades desde archivo
    // -------------------------------------------------------
    /**
     * Lee database.properties desde el classpath y construye la URL JDBC.
     * PRINCIPIO: D (Dependency Inversion) — la configuración viene del
     * exterior, no está hardcodeada en el código.
     */
    private static void cargarPropiedades() {
        Properties props = new Properties();
        try (InputStream is = ConexionDB.class.getResourceAsStream(PROPERTIES_FILE)) {
            if (is == null) {
                LoggerUtil.error("No se encontró el archivo " + PROPERTIES_FILE);
                throw new RuntimeException("Archivo de configuración no encontrado: " + PROPERTIES_FILE);
            }
            props.load(is);

            String host = props.getProperty("db.host", "localhost").trim();
            String port = props.getProperty("db.port", "5432").trim();
            String dbName = props.getProperty("db.name", "citas_medicas").trim();
            user = props.getProperty("db.user", "postgres").trim();
            password = props.getProperty("db.password", "935348536").trim();

            // Construir URL JDBC para PostgreSQL
            // Construir URL JDBC para PostgreSQL
            url = "jdbc:postgresql://" + host + ":" + port + "/" + dbName + "?prepareThreshold=0";

            // Registrar driver PostgreSQL
            Class.forName("org.postgresql.Driver");

            LoggerUtil.info("ConexionDB inicializado — URL: jdbc:postgresql://"
                    + host + ":" + port + "/" + dbName);

        } catch (IOException e) {
            LoggerUtil.error("Error leyendo database.properties", e);
            throw new RuntimeException("No se pudo leer la configuración de la BD", e);
        } catch (ClassNotFoundException e) {
            LoggerUtil.error("Driver PostgreSQL no encontrado", e);
            throw new RuntimeException("Driver org.postgresql.Driver no encontrado", e);
        }
    }

    // -------------------------------------------------------
    // Método principal: obtener conexión
    // -------------------------------------------------------
    /**
     * Retorna una conexión activa a la base de datos PostgreSQL. LOG INFO:
     * conexión exitosa. LOG ERROR: fallo de conexión.
     *
     * PRINCIPIO: DAO — toda la lógica de conexión está centralizada aquí; los
     * DAOs concretos solo llaman a este método.
     *
     * @return Connection activa
     * @throws RuntimeException si no se puede conectar a la BD
     */
    public static Connection getConnection() {
        try {

            LoggerUtil.debug("Intentando conexión JDBC");
            LoggerUtil.debug("URL: " + url);
            LoggerUtil.debug("Usuario: " + user);
            LoggerUtil.debug("Password configurada: "
                    + (password == null ? "null" : "[LONGITUD=" + password.length() + "]"));
            LoggerUtil.debug("URL: " + url);
            LoggerUtil.debug("Usuario: " + user);
            LoggerUtil.debug("Password: [" + password + "]");
            Connection conn = DriverManager.getConnection(url, user, password);

            LoggerUtil.debug("Conexión JDBC obtenida exitosamente");
            return conn;

        } catch (SQLException e) {

            LoggerUtil.error("Error al conectar con PostgreSQL");
            LoggerUtil.error("URL utilizada: " + url);
            LoggerUtil.error("Usuario utilizado: " + user);
            LoggerUtil.error("Contraseña utulizada: " + password);
            LoggerUtil.error("SQLState: " + e.getSQLState());
            LoggerUtil.error("ErrorCode: " + e.getErrorCode());
            LoggerUtil.error("Mensaje: " + e.getMessage());

            LoggerUtil.errorBD("getConnection()", e);

            throw new RuntimeException(
                    "No se pudo obtener conexión a la base de datos: "
                    + e.getMessage(), e);
        }
    }

    /**
     * Cierra una conexión de forma segura, manejando nulos y excepciones.
     *
     * @param conn conexión a cerrar (puede ser null)
     */
    public static void cerrarConexion(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
                LoggerUtil.debug("Conexión JDBC cerrada correctamente");
            } catch (SQLException e) {
                LoggerUtil.errorBD("cerrarConexion()", e);
            }
        }
    }
}
