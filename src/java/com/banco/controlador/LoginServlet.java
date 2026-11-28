package com.banco.controlador;

import com.banco.dao.UsuarioDAO;
import com.banco.modelo.Usuario;
import com.banco.util.SesionUtil;
import com.banco.util.log.ControlLog;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.apache.logging.log4j.Logger;

/**
 * Controlador del inicio de sesion (la C de MVC).
 *
 *  GET  /login -> muestra la pantalla de login (login.jsp)
 *  POST /login -> revisa el correo y la clave (contraseña), crea la sesion y
 *                 redirige a la pagina de inicio segun el rol del usuario
 *
 * @WebServlet registra el servlet en Tomcat sin tener que escribirlo en web.xml.
 *
 * @author Equipo POO941
 */
@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {

    // logger de Log4j (ver ControlLog)
    private static final Logger log = ControlLog.getLog(LoginServlet.class);

    // la vista esta dentro de WEB-INF para que nadie la abra directo por URL
    private static final String VISTA_LOGIN = "/WEB-INF/vistas/login.jsp";

    // el DAO que consulta la tabla usuario
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    /** GET: mostrar el formulario de login. */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // si ya inicio sesion no tiene sentido mostrar el login: lo mandamos a su inicio
        Usuario actual = SesionUtil.usuarioActual(request);
        if (actual != null) {
            log.debug("Ya tiene sesion, se redirige a su inicio: " + actual.getCodigoUsuario());
            response.sendRedirect(request.getContextPath() + actual.getRol().getInicio());
            return;
        }

        // mensajes que llegan por la URL desde otras paginas (?salida=1, ?expirada=1...)
        // no mostramos el texto de la URL directamente (seria inseguro), solo revisamos si viene
        if (request.getParameter("salida") != null) {
            request.setAttribute("mensaje", "Cerró sesión correctamente.");
        } else if (request.getParameter("expirada") != null) {
            request.setAttribute("error", "Su sesión expiró. Inicie sesión de nuevo.");
        } else if (request.getParameter("requerido") != null) {
            request.setAttribute("error", "Debe iniciar sesión para entrar a esa página.");
        }

        log.debug("Mostrando la pagina de login");
        // forward: el servidor pasa la peticion al JSP (la URL del navegador no cambia)
        request.getRequestDispatcher(VISTA_LOGIN).forward(request, response);
    }

    /** POST: procesar el formulario de login. */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // para leer bien las tildes que vengan en el formulario
        request.setCharacterEncoding("UTF-8");

        // 1) leer los campos del formulario (name="correo" y name="clave" en login.jsp)
        String correo = request.getParameter("correo");
        String clave = request.getParameter("clave");

        // quitamos espacios al correo (si viene null lo dejamos vacio)
        correo = (correo == null) ? "" : correo.trim();
        log.debug("Intento de inicio de sesion con el correo: " + correo);

        // 2) validar que no esten vacios
        if (correo.isEmpty() || clave == null || clave.isEmpty()) {
            log.warn("Formulario de login con campos vacios");
            mostrarError(request, response, correo, "Ingrese su correo y su clave.");
            return;
        }

        // 3) guardamos lo que escribio en un JavaBean Usuario (solo correo y clave)
        Usuario datosLogin = new Usuario();
        datosLogin.setCorreo(correo);
        datosLogin.setClave(clave);

        try {
            // 4) buscar el usuario en la base de datos con ese correo y esa clave
            Usuario usuario = usuarioDAO.autenticar(datosLogin);

            // ya no necesitamos la clave escrita: la borramos del bean
            datosLogin.setClave(null);

            if (usuario == null) {
                // no se dice si fallo el correo o la clave, asi un atacante no sabe cual adivino
                log.warn("Intento de login fallido para el correo: " + correo);
                mostrarError(request, response, correo, "Correo o clave incorrectos.");
                return;
            }

            // 5) solo los usuarios Activos pueden entrar
            if (!usuario.isActivo()) {
                log.warn("Usuario no activo intento entrar: " + correo + " (" + usuario.getEstado() + ")");
                mostrarError(request, response, correo,
                        "Su usuario está " + usuario.getEstado() + ". Contacte al administrador.");
                return;
            }

            // 6) crear la sesion
            // si habia una sesion anterior la borramos y creamos una nueva
            // (asi se evita el ataque "session fixation": reutilizar un JSESSIONID viejo)
            HttpSession vieja = request.getSession(false);
            if (vieja != null) {
                vieja.invalidate();
            }
            HttpSession sesion = request.getSession(true);   // true = crear sesion nueva

            // guardamos el JavaBean del usuario y la hora de ingreso en la sesion
            // (el bean que devolvio el DAO trae la clave en null: la contraseña no queda en la sesion)
            sesion.setAttribute(SesionUtil.USUARIO, usuario);
            sesion.setAttribute(SesionUtil.HORA_INGRESO,
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm a")));

            log.info("Inicio de sesion: " + usuario);
            log.debug("Redirigiendo a: " + usuario.getRol().getInicio());

            // 7) redireccion dinamica por rol: cada rol va a su propia pagina de inicio
            //    Administrador -> /admin/inicio, Cajero -> /cajero/inicio, Cliente -> /cliente/inicio
            //    sendRedirect hace que el navegador pida la nueva URL (asi al refrescar
            //    la pagina no se vuelve a enviar el formulario)
            response.sendRedirect(request.getContextPath() + usuario.getRol().getInicio());

        } catch (SQLException e) {
            // MySQL apagado, base no importada, etc.
            log.error("Error de base de datos en el login", e);
            mostrarError(request, response, correo,
                    "No se pudo conectar con la base de datos. Intente más tarde.");
        }
    }

    /** Vuelve a mostrar el login con un mensaje de error y el correo que ya habia escrito. */
    private void mostrarError(HttpServletRequest request, HttpServletResponse response,
                              String correo, String error) throws ServletException, IOException {
        request.setAttribute("error", error);
        request.setAttribute("correo", correo);   // para no tener que escribirlo otra vez
        request.getRequestDispatcher(VISTA_LOGIN).forward(request, response);
    }
}
