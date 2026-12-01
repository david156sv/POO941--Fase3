package com.banco.filtro;

import com.banco.dao.UsuarioDAO;
import com.banco.modelo.EstadoUsuario;
import com.banco.modelo.PaginaPortal;
import com.banco.modelo.Rol;
import com.banco.modelo.Usuario;
import com.banco.util.SesionUtil;
import com.banco.util.log.ControlLog;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import org.apache.logging.log4j.Logger;

/**
 * FILTRO 2 de seguridad: revisa que el ROL del usuario pueda entrar a la URL.
 *
 * Se ejecuta despues de SesionFiltro (el orden esta en web.xml), asi que aqui
 * ya sabemos que hay un usuario logueado.
 *
 * Reglas:
 *   /admin/...   -> solo Administrador
 *   /cajero/...  -> solo Cajero
 *   /cliente/... -> solo Cliente
 *
 * Si un Cajero escribe a mano /admin/inicio en el navegador, este filtro lo
 * detiene con error 403 (Prohibido). Asi se evitan accesos no autorizados por URL.
 *
 * @author Equipo POO941
 */
public class RolFiltro implements Filter {

    private static final Logger log = ControlLog.getLog(RolFiltro.class);
    private final UsuarioDAO usuarios = new UsuarioDAO();

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        Usuario usuario = SesionUtil.usuarioActual(request);

        // getServletPath() devuelve la URL sin el nombre del proyecto
        // ejemplo: /BancoUDBWeb/cajero/inicio -> /cajero/inicio
        String ruta = request.getServletPath();

        // ¿de que rol es esta URL?
        Rol rolNecesario = Rol.duenoDeRuta(ruta);

        // si por alguna razon no hay usuario, o el rol no coincide -> acceso denegado
        if (usuario == null || rolNecesario == null || usuario.getRol() != rolNecesario) {
            log.warn("Acceso denegado a " + ruta + " para " + usuario);
            // sendError(403) hace que Tomcat muestre la pagina de error 403 de web.xml
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;   // no seguimos
        }

        Usuario acceso;
        try {
            acceso = usuarios.obtenerPorId(usuario.getIdUsuario());
        } catch (SQLException e) {
            throw new ServletException("No se pudo verificar el acceso al portal.", e);
        }
        if (acceso == null || acceso.getEstado() != EstadoUsuario.ACTIVO || acceso.getRol() != rolNecesario) {
            javax.servlet.http.HttpSession sesion = request.getSession(false);
            if (sesion != null) {
                sesion.invalidate();
            }
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        boolean permitido;
        if ("/cajero/cuenta".equals(ruta)) {
            // Los formularios de ventanilla comparten la consulta que usa su JavaScript.
            permitido = acceso.puedeVer(PaginaPortal.CAJERO_DEPOSITO)
                    || acceso.puedeVer(PaginaPortal.CAJERO_RETIRO)
                    || acceso.puedeVer(PaginaPortal.CAJERO_TRANSFERENCIA);
        } else {
            permitido = PaginaPortal.para(rolNecesario).stream()
                    .anyMatch(pagina -> pagina.getRuta().equals(ruta) && acceso.puedeVer(pagina));
        }
        if (!permitido) {
            log.warn("Acceso a página denegado a {} en {}", acceso.getCodigoUsuario(), ruta);
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        request.setAttribute(SesionUtil.ACCESO_PORTAL, acceso);
        log.debug("Rol " + usuario.getRol() + " autorizado para " + ruta);
        // el rol es correcto: dejamos pasar
        chain.doFilter(request, response);
    }
}
