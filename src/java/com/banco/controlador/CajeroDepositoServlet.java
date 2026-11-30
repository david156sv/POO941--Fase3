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
 * Deposito en ventanilla (rol Cajero).
 *
 *  GET  /cajero/deposito -> muestra el formulario
 *  POST /cajero/deposito -> procesa el deposito y redirige (patron Post-Redirect-Get)
 *
 * La seguridad (sesion + rol Cajero) ya la revisan SesionFiltro y RolFiltro.
 * Las reglas de negocio y la transaccion estan en CajaService.
 */
@WebServlet(name = "CajeroDepositoServlet", urlPatterns = {"/cajero/deposito"})
public class CajeroDepositoServlet extends HttpServlet {

    private static final Logger log = ControlLog.getLog(CajeroDepositoServlet.class);
    private static final String VISTA = "/WEB-INF/vistas/cajero/deposito.jsp";
    private static final String URL = "/cajero/deposito";

    private final CajaService servicio = new CajaService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        MensajesFlash.leer(request);   // mensaje que dejo el POST antes del redirect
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

        // lo que escribio, para devolverselo si algo se rechaza
        Map<String, String> formulario = new HashMap<>();
        formulario.put("cuenta", cuenta);
        formulario.put("monto", montoTexto);
        formulario.put("descripcion", descripcion);

        try {
            BigDecimal monto = CajaService.parsearMonto(montoTexto);
            Movimiento mov = servicio.depositar(cajero.getCodigoUsuario(), cuenta, monto, descripcion);

            String titular = servicio.titularDe(cuenta);
            MensajesFlash.exito(request,
                    "Depósito realizado por $" + monto.setScale(2, RoundingMode.HALF_UP).toPlainString()
                  + " en la cuenta " + cuenta + (titular.isEmpty() ? "" : " (" + titular + ")")
                  + ". Nuevo saldo: $" + mov.getSaldoResultante().setScale(2, RoundingMode.HALF_UP).toPlainString() + ".");
            log.info("Deposito web confirmado por " + cajero.getCodigoUsuario() + " en cuenta " + cuenta);

        } catch (OperacionBancariaException e) {
            // rechazo por regla de negocio: el servicio ya hizo rollback
            log.warn("Deposito rechazado a " + cajero.getCodigoUsuario() + ": " + e.getMessage());
            MensajesFlash.error(request, e.getMessage());
            MensajesFlash.guardarFormulario(request, formulario);

        } catch (SQLException e) {
            log.error("Error de base de datos en el deposito de " + cajero.getCodigoUsuario(), e);
            MensajesFlash.error(request, "No se pudo conectar con la base de datos. La operación NO se realizó.");
            MensajesFlash.guardarFormulario(request, formulario);
        }

        response.sendRedirect(request.getContextPath() + URL);
    }

    private static String limpiar(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
