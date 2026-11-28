package com.banco.util.log;

import java.io.File;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.Configurator;

/**
 * Clase para controlar los logs del proyecto web usando Log4j 2.
 * Es la misma idea de la clase ControlLog del proyecto de escritorio.
 *
 * La configuracion esta en el archivo src/java/log4j2.properties (NetBeans lo copia
 * a WEB-INF/classes) y todo se guarda en el archivo registroslog.log.
 *
 * ¿Donde queda el archivo? En una aplicacion web la "carpeta actual" es la de Tomcat
 * (y cambia segun como se arranque), por eso no se guarda junto al proyecto sino en
 * la carpeta del usuario de la PC:
 *   Windows: C:\Users\SU_USUARIO\BancoUDBWeb\registroslog.log
 *   Linux/Mac: /home/SU_USUARIO/BancoUDBWeb/registroslog.log
 * Al arrancar el sistema la ruta completa se escribe en el Output de NetBeans.
 *
 * Forma de usarla en cualquier clase:
 *   private static final Logger log = ControlLog.getLog(MiClase.class);
 *   log.info("mensaje");
 *
 * Niveles que usamos (del mas bajo al mas alto):
 *   DEBUG -> detalles para nosotros los programadores (valores, consultas, etc)
 *   INFO  -> cosas normales que pasan en el sistema (inicio de sesion, se mostro una pagina...)
 *   WARN  -> algo raro pero el sistema sigue funcionando (clave incorrecta, acceso denegado)
 *   ERROR -> fallo una operacion
 *   FATAL -> fallo grave, el sistema no puede seguir (ej: no hay base de datos)
 *
 * OJO: nunca escribir la clave de un usuario en el log.
 *
 * @author Equipo POO941
 */
public class ControlLog {

    // tienen que ser los mismos datos que estan en log4j2.properties
    public static final String NOMBRE_CARPETA = "BancoUDBWeb";
    public static final String NOMBRE_ARCHIVO = "registroslog.log";

    // logger propio de esta clase
    private static final Logger log = LogManager.getLogger(ControlLog.class);

    // para que no se creen objetos de esta clase, solo se usan los metodos static
    private ControlLog() {
    }

    /**
     * Devuelve el logger de la clase que se le mande.
     * Asi en el archivo sale el nombre de la clase que genero el mensaje.
     */
    public static Logger getLog(Class<?> clase) {
        return LogManager.getLogger(clase);
    }

    // ---------------- metodos rapidos por si no se quiere declarar el logger ----------------

    public static void debug(Class<?> clase, String mensaje) {
        getLog(clase).debug(mensaje);
    }

    public static void info(Class<?> clase, String mensaje) {
        getLog(clase).info(mensaje);
    }

    public static void warn(Class<?> clase, String mensaje) {
        getLog(clase).warn(mensaje);
    }

    public static void error(Class<?> clase, String mensaje) {
        getLog(clase).error(mensaje);
    }

    public static void error(Class<?> clase, String mensaje, Throwable e) {
        getLog(clase).error(mensaje, e);
    }

    public static void fatal(Class<?> clase, String mensaje) {
        getLog(clase).fatal(mensaje);
    }

    public static void fatal(Class<?> clase, String mensaje, Throwable e) {
        getLog(clase).fatal(mensaje, e);
    }

    // ---------------- control de niveles ----------------

    /**
     * Cambia el nivel de todo el sistema mientras corre el programa.
     * Ejemplo: ControlLog.cambiarNivel("INFO") para que ya no salgan los DEBUG.
     * Si el texto no es valido se queda en DEBUG.
     */
    public static void cambiarNivel(String nivel) {
        Level nuevo = Level.toLevel(nivel, Level.DEBUG);
        Configurator.setRootLevel(nuevo);
        // tambien al paquete del banco porque en el properties tiene su propio nivel
        Configurator.setLevel("com.banco", nuevo);
        log.info("Se cambio el nivel del log a: " + nuevo);
    }

    /**
     * Cambia el nivel solo para una clase.
     * Ejemplo: ControlLog.cambiarNivel(UsuarioDAO.class, "ERROR")
     */
    public static void cambiarNivel(Class<?> clase, String nivel) {
        Level nuevo = Level.toLevel(nivel, Level.DEBUG);
        Configurator.setLevel(clase.getName(), nuevo);
        log.info("Se cambio el nivel de " + clase.getSimpleName() + " a: " + nuevo);
    }

    /** Devuelve el nivel actual del paquete com.banco */
    public static String getNivelActual() {
        return LogManager.getLogger("com.banco").getLevel().toString();
    }

    /** Ruta completa donde queda el archivo registroslog.log (carpeta del usuario/BancoUDBWeb) */
    public static String getRutaArchivo() {
        File carpeta = new File(System.getProperty("user.home"), NOMBRE_CARPETA);
        return new File(carpeta, NOMBRE_ARCHIVO).getAbsolutePath();
    }

    /**
     * Para marcar en el archivo cuando arranca la aplicacion web.
     * Lo llama AplicacionListener cuando Tomcat inicia el proyecto.
     */
    public static void iniciar() {
        log.info("==================== INICIO DEL SISTEMA BANCO UDB WEB ====================");
        log.info("Archivo de log: " + getRutaArchivo());
        log.debug("Java: " + System.getProperty("java.version") + " | Usuario: " + System.getProperty("user.name"));
    }

    /**
     * Cierra log4j y escribe lo que quede pendiente en el archivo.
     * Lo llama AplicacionListener cuando Tomcat detiene el proyecto (al final de todo).
     */
    public static void cerrar() {
        log.info("==================== FIN DEL SISTEMA BANCO UDB WEB ====================");
        LogManager.shutdown();
    }
}
