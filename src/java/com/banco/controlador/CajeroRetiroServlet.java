package com.banco.controlador;

import com.banco.excepcion.OperacionBancariaException;
import com.banco.modelo.Movimiento;
import com.banco.modelo.Usuario;
import com.banco.servicio.CajaService;
import com.banco.util.MensajesFlash;
import com.banco.util.SesionUtil;
import com.banco.util.log.ControlLog;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.Logger;

/**
 * Retiro en ventanilla (rol Cajero).
 *
 *  GET  /cajero/retiro -> muestra el formulario
 *  POST /cajero/retiro -> procesa el retiro y redirige (patron Post-Redirect-Get)
 *
 * Valida en el servidor: cuenta existente y Activa, monto valido y saldo suficiente
 * (aunque el JavaScript del navegador ya lo haya revisado, el servidor SIEMPRE vuelve a validar).
 */
@WebServlet(name = "CajeroRetiroServlet", urlPatterns = {"/cajero/retiro"})
public class CajeroRetiroServlet extends HttpServlet {

    private static final Logger log = ControlLog.getLog(CajeroRetiroServlet.class);
    private static final String VISTA = "/WEB-INF/vistas/cajero/retiro.jsp";
    private static final String URL = "/cajero/retiro";

    private final CajaService servicio = new CajaService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        MensajesFlash.leer(request);
        request.getRequestDispatcher(VISTA).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        Usuario cajero = SesionUtil.usuarioActual(request);

        String cuenta = limpiar(request.getParameter("cuenta"));
        String montoTexto = limpiar(request.getParameter("monto"));
        String descripcion = limpiar(request.getParameter("descripcion"));

        Map<String, String> formulario = new HashMap<>();
        formulario.put("cuenta", cuenta);
        formulario.put("monto", montoTexto);
        formulario.put("descripcion", descripcion);

        try {
            BigDecimal monto = CajaService.parsearMonto(montoTexto);
            Movimiento mov = servicio.retirar(cajero.getCodigoUsuario(), cuenta, monto, descripcion);

            String titular = servicio.titularDe(cuenta);
            MensajesFlash.exito(request,
                    "Retiro realizado por $" + monto.setScale(2, RoundingMode.HALF_UP).toPlainString()
                  + " de la cuenta " + cuenta + (titular.isEmpty() ? "" : " (" + titular + ")")
                  + ". Nuevo saldo: $" + mov.getSaldoResultante().setScale(2, RoundingMode.HALF_UP).toPlainString() + ".");
            log.info("Retiro web confirmado por " + cajero.getCodigoUsuario() + " en cuenta " + cuenta);

        } catch (OperacionBancariaException e) {
            log.warn("Retiro rechazado a " + cajero.getCodigoUsuario() + ": " + e.getMessage());
            MensajesFlash.error(request, e.getMessage());
            MensajesFlash.guardarFormulario(request, formulario);

        } catch (SQLException e) {
            log.error("Error de base de datos en el retiro de " + cajero.getCodigoUsuario(), e);
            MensajesFlash.error(request, "No se pudo conectar con la base de datos. La operación NO se realizó.");
            MensajesFlash.guardarFormulario(request, formulario);
        }

        response.sendRedirect(request.getContextPath() + URL);
    }

    private static String limpiar(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
