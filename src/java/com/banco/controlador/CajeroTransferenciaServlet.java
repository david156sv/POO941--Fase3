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
 * Transferencia asistida en ventanilla (rol Cajero).
 *
 *  GET  /cajero/transferencia -> muestra el formulario
 *  POST /cajero/transferencia -> procesa la transferencia y redirige (Post-Redirect-Get)
 *
 * A diferencia de /cliente/transferencia, aqui el cajero puede mover dinero entre
 * CUALQUIER par de cuentas Activas (atiende al cliente en ventanilla).
 * La operacion es todo o nada: commit si todo sale bien, rollback si algo falla.
 */
@WebServlet(name = "CajeroTransferenciaServlet", urlPatterns = {"/cajero/transferencia"})
public class CajeroTransferenciaServlet extends HttpServlet {

    private static final Logger log = ControlLog.getLog(CajeroTransferenciaServlet.class);
    private static final String VISTA = "/WEB-INF/vistas/cajero/transferencia.jsp";
    private static final String URL = "/cajero/transferencia";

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

        String origen = limpiar(request.getParameter("origen"));
        String destino = limpiar(request.getParameter("destino"));
        String montoTexto = limpiar(request.getParameter("monto"));
        String descripcion = limpiar(request.getParameter("descripcion"));

        Map<String, String> formulario = new HashMap<>();
        formulario.put("origen", origen);
        formulario.put("destino", destino);
        formulario.put("monto", montoTexto);
        formulario.put("descripcion", descripcion);

        try {
            BigDecimal monto = CajaService.parsearMonto(montoTexto);
            Movimiento mov = servicio.transferir(cajero.getCodigoUsuario(), origen, destino, monto, descripcion);

            String titularOrigen = servicio.titularDe(origen);
            String titularDestino = servicio.titularDe(destino);
            MensajesFlash.exito(request,
                    "Transferencia realizada por $" + monto.setScale(2, RoundingMode.HALF_UP).toPlainString()
                  + " desde la cuenta " + origen + (titularOrigen.isEmpty() ? "" : " (" + titularOrigen + ")")
                  + " hacia la cuenta " + destino + (titularDestino.isEmpty() ? "" : " (" + titularDestino + ")")
                  + ". Nuevo saldo de la cuenta origen: $"
                  + mov.getSaldoResultante().setScale(2, RoundingMode.HALF_UP).toPlainString() + ".");
            log.info("Transferencia web de ventanilla confirmada por " + cajero.getCodigoUsuario()
                    + ": " + origen + " -> " + destino);

        } catch (OperacionBancariaException e) {
            // rechazo por regla de negocio: el servicio ya hizo rollback
            log.warn("Transferencia de ventanilla rechazada a " + cajero.getCodigoUsuario() + ": " + e.getMessage());
            MensajesFlash.error(request, e.getMessage());
            MensajesFlash.guardarFormulario(request, formulario);

        } catch (SQLException e) {
            log.error("Error de base de datos en la transferencia de " + cajero.getCodigoUsuario(), e);
            MensajesFlash.error(request, "No se pudo conectar con la base de datos. La operación NO se realizó.");
            MensajesFlash.guardarFormulario(request, formulario);
        }

        response.sendRedirect(request.getContextPath() + URL);
    }

    private static String limpiar(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
