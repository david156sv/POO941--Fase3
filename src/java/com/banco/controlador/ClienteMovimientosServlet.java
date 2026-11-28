package com.banco.controlador;

import com.banco.dao.CuentaDAO;
import com.banco.dao.MovimientoDAO;
import com.banco.modelo.Cuenta;
import com.banco.modelo.Movimiento;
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


@WebServlet(name = "ClienteMovimientosServlet", urlPatterns = {"/cliente/movimientos"})
public class ClienteMovimientosServlet extends HttpServlet {

    private static final Logger log = ControlLog.getLog(ClienteMovimientosServlet.class);
    private static final String VISTA = "/WEB-INF/vistas/cliente/movimientos.jsp";
    private static final String TODOS = "Todos";

    private final CuentaDAO cuentaDAO = new CuentaDAO();
    private final MovimientoDAO movimientoDAO = new MovimientoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario u = SesionUtil.usuarioActual(request);
        MensajesFlash.leer(request);

        String numero = limpiar(request.getParameter("cuenta"));
        String tipo = limpiar(request.getParameter("tipo"));
        if (tipo.isEmpty()) {
            tipo = TODOS;
        }

        List<Cuenta> cuentas = new ArrayList<>();
        List<Movimiento> movimientos = new ArrayList<>();
        Cuenta cuentaFiltrada = null;

        try {
            cuentas = cuentaDAO.listarPorUsuario(u.getIdUsuario());   // para el combo del filtro

            if (numero.isEmpty()) {
                movimientos = movimientoDAO.listarPorUsuario(u.getIdUsuario());
            } else {
                // AQUI esta el control de propiedad
                cuentaFiltrada = cuentaDAO.obtenerPropia(u.getIdUsuario(), numero);
                if (cuentaFiltrada == null) {
                    log.warn("El usuario " + u.getCodigoUsuario()
                            + " intento ver movimientos de la cuenta ajena/inexistente " + numero);
                    request.setAttribute("error",
                            "La cuenta indicada no existe o no pertenece a su usuario.");
                    numero = "";   // el combo vuelve a "Todas mis cuentas"
                } else {
                    movimientos = movimientoDAO.listarPorCuenta(cuentaFiltrada.getIdCuenta());
                }
            }
            movimientos = filtrarPorTipo(movimientos, tipo);
            log.info("Historial de " + u.getCodigoUsuario() + ": " + movimientos.size()
                    + " movimiento(s) [cuenta=" + (numero.isEmpty() ? "todas" : numero) + ", tipo=" + tipo + "]");

        } catch (SQLException e) {
            log.error("Error al consultar el historial del usuario " + u.getIdUsuario(), e);
            request.setAttribute("error", "No se pudo cargar su historial. Intente más tarde.");
        }

        request.setAttribute("cuentas", cuentas);
        request.setAttribute("movimientos", movimientos);
        request.setAttribute("cuentaSeleccionada", numero);
        request.setAttribute("tipoSeleccionado", tipo);
        request.setAttribute("cuentaFiltrada", cuentaFiltrada);

        request.getRequestDispatcher(VISTA).forward(request, response);
    }

    /** Filtro por tipo hecho en memoria . */
    private List<Movimiento> filtrarPorTipo(List<Movimiento> lista, String tipo) {
        if (TODOS.equalsIgnoreCase(tipo)) {
            return lista;
        }
        List<Movimiento> filtrada = new ArrayList<>();
        for (Movimiento m : lista) {
            if (m.getTipoMovimiento() != null
                    && m.getTipoMovimiento().getEtiqueta().equalsIgnoreCase(tipo)) {
                filtrada.add(m);
            }
        }
        return filtrada;
    }

    private static String limpiar(String texto) {
        return texto == null ? "" : texto.trim();
    }
}