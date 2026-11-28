package com.banco.controlador;

import com.banco.dao.CuentaDAO;
import com.banco.modelo.Cuenta;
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


@WebServlet(name = "ClienteCuentasServlet", urlPatterns = {"/cliente/cuentas"})
public class ClienteCuentasServlet extends HttpServlet {

    private static final Logger log = ControlLog.getLog(ClienteCuentasServlet.class);
    private static final String VISTA = "/WEB-INF/vistas/cliente/cuentas.jsp";

    private final CuentaDAO cuentaDAO = new CuentaDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Usuario u = SesionUtil.usuarioActual(request);
        MensajesFlash.leer(request);

        List<Cuenta> cuentas = new ArrayList<>();
        try {
            // el DAO filtra por id_usuario: solo trae las cuentas de este cliente
            cuentas = cuentaDAO.listarPorUsuario(u.getIdUsuario());
            log.info("Consulta de saldos de " + u.getCodigoUsuario() + ": " + cuentas.size() + " cuenta(s)");
        } catch (SQLException e) {
            log.error("Error al consultar las cuentas del usuario " + u.getIdUsuario(), e);
            request.setAttribute("error", "No se pudieron cargar sus cuentas. Intente más tarde.");
        }

        // datos para la vista
        request.setAttribute("cuentas", cuentas);
        request.setAttribute("resumen", new ResumenCuentas(cuentas));

        request.getRequestDispatcher(VISTA).forward(request, response);
    }
}