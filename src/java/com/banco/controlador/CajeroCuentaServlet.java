package com.banco.controlador;

import com.banco.dao.CuentaDAO;
import com.banco.modelo.Cuenta;
import com.banco.util.log.ControlLog;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.Logger;

/**
 * Consulta de una cuenta para los formularios de ventanilla (la llama caja.js).
 *
 *  GET /cajero/cuenta?numero=100000000002  ->  JSON con titular, estado y saldo
 *
 * Sirve para que el cajero VEA a quien pertenece la cuenta antes de operar y para
 * validar en el navegador que la cuenta exista, este Activa y tenga saldo suficiente.
 * Solo devuelve datos de consulta: no modifica nada. Como esta bajo /cajero/*,
 * SesionFiltro y RolFiltro tambien la protegen (solo Cajero).
 */
@WebServlet(name = "CajeroCuentaServlet", urlPatterns = {"/cajero/cuenta"})
public class CajeroCuentaServlet extends HttpServlet {

    private static final Logger log = ControlLog.getLog(CajeroCuentaServlet.class);

    private final CuentaDAO cuentaDAO = new CuentaDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");
        PrintWriter out = response.getWriter();

        String numero = request.getParameter("numero");
        numero = numero == null ? "" : numero.trim();

        if (!numero.matches("\\d{10,20}")) {
            out.print("{\"existe\":false,\"mensaje\":\"El número de cuenta debe tener entre 10 y 20 dígitos.\"}");
            return;
        }

        try {
            Cuenta c = cuentaDAO.obtenerPorNumero(numero);
            if (c == null) {
                out.print("{\"existe\":false,\"mensaje\":\"No existe una cuenta con ese número.\"}");
                return;
            }
            out.print("{\"existe\":true"
                    + ",\"titular\":\"" + escapar(c.getNombreTitular()) + "\""
                    + ",\"tipo\":\"" + escapar(String.valueOf(c.getTipoCuenta())) + "\""
                    + ",\"estado\":\"" + escapar(String.valueOf(c.getEstado())) + "\""
                    + ",\"operable\":" + c.isOperable()
                    + ",\"saldo\":\"" + c.getSaldoTexto() + "\"}");
        } catch (SQLException e) {
            log.error("Error al consultar la cuenta " + numero, e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\":true}");
        }
    }

    /** Escapa un texto para meterlo dentro de un string JSON. */
    private static String escapar(String texto) {
        if (texto == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (char c : texto.toCharArray()) {
            switch (c) {
                case '"':  sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n");  break;
                case '\r': sb.append("\\r");  break;
                case '\t': sb.append("\\t");  break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }
}
