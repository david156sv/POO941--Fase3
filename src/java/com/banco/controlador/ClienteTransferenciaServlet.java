package com.banco.controlador;

import com.banco.dao.CuentaDAO;
import com.banco.excepcion.OperacionBancariaException;
import com.banco.modelo.Cuenta;
import com.banco.modelo.Movimiento;
import com.banco.modelo.Usuario;
import com.banco.servicio.TransferenciaService;
import com.banco.util.MensajesFlash;
import com.banco.util.SesionUtil;
import com.banco.util.log.ControlLog;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.Logger;


@WebServlet(name = "ClienteTransferenciaServlet", urlPatterns = {"/cliente/transferencia"})
public class ClienteTransferenciaServlet extends HttpServlet {

    private static final Logger log = ControlLog.getLog(ClienteTransferenciaServlet.class);
    private static final String VISTA = "/WEB-INF/vistas/cliente/transferencia.jsp";
    private static final String URL = "/cliente/transferencia";

    private final CuentaDAO cuentaDAO = new CuentaDAO();
    private final TransferenciaService servicio = new TransferenciaService();

    /** GET: mostrar el formulario. */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario u = SesionUtil.usuarioActual(request);
        MensajesFlash.leer(request);   // mensaje que dejo el POST antes del redirect
        cargarCuentas(request, u);
        request.getRequestDispatcher(VISTA).forward(request, response);
    }

    /** POST: ejecutar la transferencia. */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        Usuario u = SesionUtil.usuarioActual(request);

        String origen = limpiar(request.getParameter("origen"));
        String destino = limpiar(request.getParameter("destino"));
        String montoTexto = limpiar(request.getParameter("monto"));
        String descripcion = limpiar(request.getParameter("descripcion"));

        // lo que escribio, para devolverselo si algo se rechaza
        Map<String, String> formulario = new HashMap<>();
        formulario.put("origen", origen);
        formulario.put("destino", destino);
        formulario.put("monto", montoTexto);
        formulario.put("descripcion", descripcion);

        // 1) convertir el monto (acepta coma o punto decimal)
        BigDecimal monto;
        try {
            monto = new BigDecimal(montoTexto.replace(',', '.'));
        } catch (NumberFormatException e) {
            log.warn("Monto invalido escrito por " + u.getCodigoUsuario() + ": " + montoTexto);
            MensajesFlash.error(request, "El monto debe ser un número decimal, por ejemplo: 250.00");
            MensajesFlash.guardarFormulario(request, formulario);
            response.sendRedirect(request.getContextPath() + URL);
            return;
        }

        // 2) delegar TODA la regla de negocio al servicio
        try {
            Movimiento mov = servicio.transferir(u.getIdUsuario(), origen, destino, monto, descripcion);

            Cuenta cDestino = cuentaDAO.obtenerPorNumero(destino);
            String titular = (cDestino == null || cDestino.getNombreTitular() == null)
                    ? "" : " (" + cDestino.getNombreTitular() + ")";

            MensajesFlash.exito(request,
                    "Transferencia realizada por $" + monto.setScale(2, RoundingMode.HALF_UP).toPlainString()
                  + " desde su cuenta " + origen
                  + " hacia la cuenta " + destino + titular
                  + ". Nuevo saldo de su cuenta " + origen + ": $"
                  + mov.getSaldoResultante().setScale(2, RoundingMode.HALF_UP).toPlainString() + ".");

            log.info("Transferencia web confirmada para " + u.getCodigoUsuario()
                    + ": " + origen + " -> " + destino);

        } catch (OperacionBancariaException e) {
            // rechazo por regla de negocio: el servicio ya hizo rollback
            log.warn("Transferencia rechazada a " + u.getCodigoUsuario() + ": " + e.getMessage());
            MensajesFlash.error(request, e.getMessage());
            MensajesFlash.guardarFormulario(request, formulario);

        } catch (SQLException e) {
            log.error("Error de base de datos en la transferencia de " + u.getCodigoUsuario(), e);
            MensajesFlash.error(request,
                    "No se pudo conectar con la base de datos. La operación NO se realizó.");
            MensajesFlash.guardarFormulario(request, formulario);
        }

        response.sendRedirect(request.getContextPath() + URL);
    }

    private void cargarCuentas(HttpServletRequest request, Usuario u) {
        List<Cuenta> cuentas = new ArrayList<>();
        try {
            cuentas = cuentaDAO.listarActivasPorUsuario(u.getIdUsuario());
        } catch (SQLException e) {
            log.error("Error al cargar las cuentas activas del usuario " + u.getIdUsuario(), e);
            request.setAttribute("error", "No se pudieron cargar sus cuentas. Intente más tarde.");
        }
        request.setAttribute("cuentas", cuentas);
    }

    private static String limpiar(String texto) {
        return texto == null ? "" : texto.trim();
    }
}