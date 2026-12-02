package com.banco.util;

import com.banco.util.log.ControlLog;
import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Enumeration;
import org.apache.logging.log4j.Logger;

/**
 * Listener que se ejecuta cuando Tomcat INICIA y cuando DETIENE la aplicacion
 * (al arrancar/cerrar Tomcat o cuando NetBeans vuelve a desplegar el proyecto).
 * Antes se llamaba LimpiezaListener; ahora tambien controla el inicio y fin del log.
 *
 * Al iniciar:  marca en registroslog.log que arranco el sistema (ControlLog.iniciar()).
 * Al detener:  1) cierra el driver de MySQL. El driver deja un hilo trabajando en segundo
 *                 plano; si no lo cerramos, en cada nuevo despliegue Tomcat muestra errores
 *                 largos en la consola ("Illegal access: this web application instance has
 *                 been stopped already") y se va gastando memoria.
 *              2) cierra Log4j (ControlLog.cerrar()) para que escriba todo en el archivo.
 *                 Va de ultimo para que se pueda registrar todo lo anterior.
 *
 * @WebListener registra la clase en Tomcat automaticamente.
 *
 * @author Equipo POO941
 */
@WebListener
public class AplicacionListener implements ServletContextListener {

    private static final Logger log = ControlLog.getLog(AplicacionListener.class);

 @Override
    public void contextInitialized(ServletContextEvent sce) {
        ControlLog.iniciar();
        log.info("Aplicacion desplegada en: " + sce.getServletContext().getContextPath());
        log.debug("Servidor: " + sce.getServletContext().getServerInfo());

        // Dejar en evidencia en el log del modo de persistencia y de la BD.
        // Sirve como comprobante de despliegue en la documentacion.
        log.info("Persistencia: " + ConexionDB.diagnostico());
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        log.info("Deteniendo la aplicacion " + sce.getServletContext().getContextPath());

        // Con pool JNDI, Tomcat es dueno del DataSource y lo cierra solo
        // (closeMethod="close" en context.xml). Sin pool, la limpieza es nuestra.
        if (!ConexionDB.usaPool()) {
            ClassLoader miCargador = Thread.currentThread().getContextClassLoader();
            Enumeration<Driver> drivers = DriverManager.getDrivers();
            while (drivers.hasMoreElements()) {
                Driver driver = drivers.nextElement();
                if (driver.getClass().getClassLoader() == miCargador) {
                    try {
                        DriverManager.deregisterDriver(driver);
                        log.debug("Driver quitado: " + driver.getClass().getName());
                    } catch (SQLException e) {
                        log.error("No se pudo quitar el driver " + driver, e);
                    }
                }
            }
            AbandonedConnectionCleanupThread.checkedShutdown();
            log.debug("Hilo de limpieza del driver de MySQL detenido");
        } else {
            log.debug("Pool JNDI activo: Tomcat se encarga de cerrar el DataSource");
        }

        ControlLog.cerrar(); 
    }
}
