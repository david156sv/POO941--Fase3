package com.banco.controlador;

import com.banco.dao.CuentaDAO;
import com.banco.dao.MovimientoDAO;
import com.banco.modelo.Cuenta;
import com.banco.modelo.Movimiento;
import com.banco.modelo.PaginaPortal;
import com.banco.modelo.ResumenCuentas;
import com.banco.modelo.Usuario;
import com.banco.util.MensajesFlash;
import com.banco.util.SesionUtil;
import com.banco.util.log.ControlLog;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.Logger;


/**
 * Controlador de la pagina de inicio del rol Cliente.
 *
 *  GET /cliente/inicio -> muestra /WEB-INF/vistas/cliente/inicio.jsp
 *
 * Aqui NO se revisa si el usuario inicio sesion ni su rol: eso ya lo hicieron
 * los filtros SesionFiltro y RolFiltro antes de llegar a este servlet
 * (estan configurados en web.xml para todas las URL que empiezan con /cliente/).
 * Si un usuario que no es Cliente escribe esta URL, RolFiltro lo bloquea con error 403.
 *
 * Las opciones propias del rol (cuentas, transacciones, etc.) las agregan los
 * demas integrantes del equipo; la Persona 1 solo deja lista la pagina y la seguridad.
 *
 * @author Equipo POO941
 */
@WebServlet(name = "ClienteServlet", urlPatterns = {"/cliente/inicio"})
public class ClienteServlet extends HttpServlet {

    private static final Logger log = ControlLog.getLog(ClienteServlet.class);
    private static final String VISTA = "/WEB-INF/vistas/cliente/inicio.jsp";
    private static final int ULTIMOS = 5;

    private final CuentaDAO cuentaDAO = new CuentaDAO();
    private final MovimientoDAO movimientoDAO = new MovimientoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario u = SesionUtil.accesoActual(request);
        MensajesFlash.leer(request);

        List<Cuenta> cuentas = new ArrayList<>();
        List<Movimiento> ultimos = new ArrayList<>();
        try {
            if (u.puedeVer(PaginaPortal.CLIENTE_CUENTAS)) {
                cuentas = cuentaDAO.listarPorUsuario(u.getIdUsuario());
            }
            if (u.puedeVer(PaginaPortal.CLIENTE_MOVIMIENTOS)) {
                ultimos = movimientoDAO.listarUltimosPorUsuario(u.getIdUsuario(), ULTIMOS);
            }
        } catch (SQLException e) {
            log.error("Error al cargar el resumen del usuario " + u.getIdUsuario(), e);
            request.setAttribute("error", "No se pudo cargar su resumen. Intente más tarde.");
        }

        request.setAttribute("cuentas", cuentas);
        request.setAttribute("resumen", new ResumenCuentas(cuentas));
        request.setAttribute("ultimosMovimientos", ultimos);

        log.info("Pagina de inicio de cliente mostrada a: " + u.getCodigoUsuario());
        request.getRequestDispatcher(VISTA).forward(request, response);
    }
}
