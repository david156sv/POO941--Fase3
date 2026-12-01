package com.banco.util;

import com.banco.modelo.Usuario;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * Metodos de ayuda para manejar la sesion (HttpSession).
 *
 * La sesion es un espacio en el servidor que Tomcat le da a cada navegador.
 * Tomcat reconoce al navegador por la cookie JSESSIONID.
 * Ahi guardamos el usuario que inicio sesion para saber quien es en cada pagina.
 *
 * @author Equipo POO941
 */
public class SesionUtil {

    // nombre con el que se guarda el usuario en la sesion
    // (los JSP lo usan con <jsp:useBean id="usuarioLogueado" ... scope="session"/>)
    public static final String USUARIO = "usuarioLogueado";

    // nombre con el que se guarda la hora en que inicio sesion
    public static final String HORA_INGRESO = "horaIngreso";
    public static final String ACCESO_PORTAL = "accesoPortal";

    private SesionUtil() {
    }

    public static Usuario accesoActual(HttpServletRequest request) {
        return (Usuario) request.getAttribute(ACCESO_PORTAL);
    }

    /**
     * Devuelve el usuario que inicio sesion, o null si no hay nadie logueado.
     * getSession(false) NO crea una sesion nueva si no existe.
     */
    public static Usuario usuarioActual(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion == null) {
            return null;   // no hay sesion
        }
        return (Usuario) sesion.getAttribute(USUARIO);
    }
}
