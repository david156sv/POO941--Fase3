package com.banco.util;

import com.banco.util.log.ControlLog;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import org.apache.logging.log4j.Logger;

/**
 * Capa de acceso a MySQL del sistema web.
 *
 * MODO 1 - POOL JNDI (el normal dentro de Tomcat):
 *   Busca el DataSource "java:comp/env/jdbc/BancoUDB" declarado en
 *   META-INF/context.xml. Tomcat mantiene conexiones abiertas y las reutiliza:
 *     - abrir una conexion (TCP + autenticacion) cuesta tiempo; con pool se
 *       reutiliza y la pagina responde mas rapido;
 *     - maxActive limita las conexiones y no se agota MySQL;
 *     - testOnBorrow descarta las conexiones que MySQL cerro por inactividad.
 *
 * MODO 2 - RESPALDO con DriverManager:
 *   Si el pool no esta declarado o no logra entregar una conexion, se abre una
 *   conexion directa. El sistema NUNCA queda inutilizable por un problema de
 *   configuracion del pool (degradacion controlada, queda registrada en el log).
 *
 * IMPORTANTE: quien llama DEBE cerrar la conexion (try-with-resources).
 * Con pool, close() no la destruye: la DEVUELVE al pool.
 */
public class ConexionDB {

    private static final Logger log = ControlLog.getLog(ConexionDB.class);

    public static final String JNDI_POOL = "java:comp/env/jdbc/BancoUDB";


    private static final String HOST     = System.getenv().getOrDefault("BANCO_DB_HOST", "localhost");
    private static final String PUERTO   = System.getenv().getOrDefault("BANCO_DB_PUERTO", "3306");
    private static final String BASE     = System.getenv().getOrDefault("BANCO_DB_BASE", "banco_udb");
    private static final String USUARIO  = System.getenv().getOrDefault("BANCO_DB_USUARIO", "root");
    private static final String PASSWORD = System.getenv().getOrDefault("BANCO_DB_PASSWORD", "");

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PUERTO + "/" + BASE
            + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&characterEncoding=UTF-8";

    private static volatile DataSource pool;
    private static boolean avisoSinPool = false;  

    private ConexionDB() {
    }

    public static Connection getConexion() throws SQLException {
        DataSource ds = obtenerPool();
        if (ds != null) {
            try {
                Connection con = ds.getConnection();
                log.debug("Conexion prestada del pool");
                return con;
            } catch (SQLException e) {
                log.error("El pool no entrego una conexion (" + e.getMessage()
                        + "). Se intentara conexion directa.", e);
            }
        }
        return conexionDirecta();
    }

    public static boolean usaPool() {
        return obtenerPool() != null;
    }


    private static DataSource obtenerPool() {
        DataSource ds = pool;
        if (ds != null) {
            return ds;
        }
        synchronized (ConexionDB.class) {
            if (pool != null) {
                return pool;
            }
            try {
                Context init = new InitialContext();
                pool = (DataSource) init.lookup(JNDI_POOL);
                log.info("Pool de conexiones JNDI activo: " + JNDI_POOL);
            } catch (NamingException e) {
                if (!avisoSinPool) {
                    avisoSinPool = true;
                    log.warn("No se encontro " + JNDI_POOL
                            + ". Revise META-INF/context.xml y el <resource-ref> de web.xml. "
                            + "Mientras tanto se usa conexion directa. " + e.getMessage());
                }
            }
            return pool;
        }
    }


    private static Connection conexionDirecta() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            log.debug("Abriendo conexion directa: " + URL);
            return DriverManager.getConnection(URL, USUARIO, PASSWORD);
        } catch (ClassNotFoundException e) {
            log.fatal("No se encontro el driver de MySQL (falta el .jar en WEB-INF/lib)", e);
            throw new SQLException("No se encontró el driver de MySQL (falta el .jar)", e);
        } catch (SQLException e) {
            log.fatal("No se pudo conectar a la base de datos " + BASE + ": " + e.getMessage());
            throw e;
        }
    }

    /**
     * Diagnostico para el manual de despliegue: dice si hay pool, si la BD
     * responde y que versiones se usan. Nunca devuelve la contraseña.
     * Lo llama AplicacionListener al arrancar la aplicacion.
     */
    public static String diagnostico() {
        StringBuilder sb = new StringBuilder();
        sb.append("Modo=").append(usaPool() ? "POOL JNDI" : "DriverManager (respaldo)");
        try (Connection con = getConexion()) {
            DatabaseMetaData md = con.getMetaData();
            sb.append(" | Conexion=OK")
              .append(" | BD=").append(md.getDatabaseProductName())
              .append(" ").append(md.getDatabaseProductVersion())
              .append(" | Driver=").append(md.getDriverName())
              .append(" ").append(md.getDriverVersion());
        } catch (SQLException e) {
            sb.append(" | Conexion=FALLO -> ").append(e.getMessage());
        }
        return sb.toString();
    }
}