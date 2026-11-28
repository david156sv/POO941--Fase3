package com.banco.controlador;

import com.banco.util.log.ControlLog;
import com.banco.modelo.Usuario;
import com.banco.util.SesionUtil;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.apache.logging.log4j.Logger;

/**
 * Controlador de la pagina de inicio del rol Administrador.
 *
 *  GET /admin/inicio -> muestra /WEB-INF/vistas/admin/inicio.jsp
 *
 * Aqui NO se revisa si el usuario inicio sesion ni su rol: eso ya lo hicieron
 * los filtros SesionFiltro y RolFiltro antes de llegar a este servlet
 * (estan configurados en web.xml para todas las URL que empiezan con /admin/).
 * Si un usuario que no es Administrador escribe esta URL, RolFiltro lo bloquea con error 403.
 *
 * Las opciones propias del rol (cuentas, transacciones, etc.) las agregan los
 * demas integrantes del equipo; la Persona 1 solo deja lista la pagina y la seguridad.
 *
 * @author Equipo POO941
 */
@WebServlet(name = "AdminServlet", urlPatterns = {"/admin/inicio"})
public class AdminServlet extends HttpServlet {

    private static final Logger log = ControlLog.getLog(AdminServlet.class);

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Usuario u = SesionUtil.usuarioActual(request);
        log.info("Pagina de inicio de admin mostrada a: " + u.getCodigoUsuario());
        // la vista esta en WEB-INF: solo se puede abrir pasando por este servlet
        request.getRequestDispatcher("/WEB-INF/vistas/admin/inicio.jsp").forward(request, response);
    }
}
