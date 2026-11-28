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
        // primera linea del log cada vez que arranca la aplicacion
        ControlLog.iniciar();
        log.info("Aplicacion desplegada en: " + sce.getServletContext().getContextPath());
        log.debug("Servidor: " + sce.getServletContext().getServerInfo());
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        log.info("Deteniendo la aplicacion " + sce.getServletContext().getContextPath());

        // 1) quitamos del DriverManager los drivers que cargo esta aplicacion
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
        // 2) detenemos el hilo de limpieza del driver de MySQL
        AbandonedConnectionCleanupThread.checkedShutdown();
        log.debug("Hilo de limpieza del driver de MySQL detenido");

        // 3) al final cerramos log4j (despues de esto ya no se puede escribir en el log)
        ControlLog.cerrar();
    }
}
