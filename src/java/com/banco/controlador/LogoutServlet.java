package com.banco.controlador;

import com.banco.modelo.Usuario;
import com.banco.util.SesionUtil;
import com.banco.util.log.ControlLog;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import org.apache.logging.log4j.Logger;

/**
 * Controlador del cierre de sesion.
 *
 *  POST /logout (boton "Cerrar sesión" del encabezado) o GET /logout (si se escribe la URL)
 *
 * Borra la sesion del servidor y manda al usuario al login con un mensaje.
 *
 * @author Equipo POO941
 */
@WebServlet(name = "LogoutServlet", urlPatterns = {"/logout"})
public class LogoutServlet extends HttpServlet {

    // logger de Log4j (ver ControlLog)
    private static final Logger log = ControlLog.getLog(LogoutServlet.class);

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        cerrarSesion(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        cerrarSesion(request, response);
    }

    private void cerrarSesion(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        // getSession(false): solo la obtenemos si existe, no creamos una nueva
        HttpSession sesion = request.getSession(false);
        if (sesion != null) {
            Usuario u = (Usuario) sesion.getAttribute(SesionUtil.USUARIO);
            if (u != null) {
                log.info("Cierre de sesion: " + u);
            }
            // invalidate() borra la sesion y todo lo que tenia guardado
            sesion.invalidate();
        } else {
            log.debug("Se pidio cerrar sesion pero no habia sesion abierta");
        }

        // tambien borramos la cookie JSESSIONID del navegador (con edad 0 el navegador la elimina)
        // asi, si vuelve a una pagina privada, le pide iniciar sesion y no le dice "sesion expirada"
        Cookie cookie = new Cookie("JSESSIONID", "");
        cookie.setPath(request.getContextPath());   // misma ruta con la que Tomcat la creo
        cookie.setMaxAge(0);
        cookie.setHttpOnly(true);
        response.addCookie(cookie);
        log.debug("Cookie JSESSIONID borrada, redirigiendo al login");

        // redirigimos al login con ?salida=1 para que muestre "Cerró sesión correctamente"
        response.sendRedirect(request.getContextPath() + "/login?salida=1");
    }
}
