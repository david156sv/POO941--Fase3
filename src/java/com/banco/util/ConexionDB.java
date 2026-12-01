package com.banco.util;

// Clases de JDBC (vienen con Java) para conectarnos a MySQL
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
// clases para el log (Log4j)
import com.banco.util.log.ControlLog;
import org.apache.logging.log4j.Logger;

/**
 * Clase para conectarse a la base de datos banco_udb de MySQL (XAMPP).
 *
 * Es la misma clase ConexionDB del proyecto de escritorio, copiada para la web.
 * Cada vez que un DAO necesita la base de datos llama a ConexionDB.getConexion()
 * y al terminar la conexion se cierra sola con try-with-resources.
 *
 * El driver de MySQL (mysql-connector-j-26.7.0.jar) esta en la carpeta lib del
 * proyecto y NetBeans lo copia a WEB-INF/lib dentro del .war, asi Tomcat lo encuentra.
 *
 * @author Equipo POO941
 */
public class ConexionDB {

    // logger de Log4j: los mensajes van a registroslog.log y al Output de NetBeans
    private static final Logger log = ControlLog.getLog(ConexionDB.class);

    // datos del servidor de MySQL (los mismos de XAMPP)
    private static final String HOST     = System.getenv().getOrDefault("BANCO_DB_HOST", "localhost");   // la base esta en la misma PC
    private static final String PUERTO   = System.getenv().getOrDefault("BANCO_DB_PUERTO", "3306");        // puerto normal de MySQL
    private static final String BASE     = System.getenv().getOrDefault("BANCO_DB_BASE", "banco_udb");   // nombre de la base de datos
    private static final String USUARIO  = System.getenv().getOrDefault("BANCO_DB_USUARIO", "root");        // usuario de MySQL
    private static final String PASSWORD = System.getenv().getOrDefault("BANCO_DB_PASSWORD", "");            // en XAMPP root no tiene clave

    // URL de conexion JDBC armada con los datos de arriba
    // useSSL=false -> no usar SSL en local, serverTimezone=UTC -> zona horaria,
    // allowPublicKeyRetrieval=true -> permite conectar con usuarios de MySQL 8,
    // characterEncoding=UTF-8 -> para que las tildes y la ñ se lean bien
    private static final String URL = "jdbc:mysql://" + HOST + ":" + PUERTO + "/" + BASE
            + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&characterEncoding=UTF-8";

    // constructor privado: no se crean objetos de esta clase, todo es static
    private ConexionDB() {
    }

    /**
     * Abre una conexion nueva con MySQL.
     * Quien la use debe cerrarla (lo mejor es usar try-with-resources).
     */
    public static Connection getConexion() throws SQLException {
        try {
            // cargamos la clase del driver de MySQL (viene en el .jar de WEB-INF/lib)
            Class.forName("com.mysql.cj.jdbc.Driver");
            log.debug("Conectando a la base de datos: " + URL);
            // abrimos la conexion y la devolvemos
            Connection con = DriverManager.getConnection(URL, USUARIO, PASSWORD);
            log.debug("Conexion abierta con la base " + BASE);
            return con;
        } catch (ClassNotFoundException e) {
            // si entra aqui es porque falta el .jar del driver en el proyecto
            log.fatal("No se encontro el driver de MySQL (falta el .jar en WEB-INF/lib)", e);
            throw new SQLException("No se encontró el driver de MySQL (falta el .jar)", e);
        } catch (SQLException e) {
            // MySQL apagado, la base no existe o el usuario/clave de MySQL estan mal
            log.fatal("No se pudo conectar a la base de datos " + BASE + ": " + e.getMessage());
            throw e;   // la volvemos a lanzar para que el DAO y el servlet se enteren
        }
    }
}
