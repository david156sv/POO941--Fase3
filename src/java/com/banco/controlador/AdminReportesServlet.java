package com.banco.controlador;

import com.banco.dao.CuentaDAO;
import com.banco.dao.MovimientoDAO;
import com.banco.modelo.Cuenta;
import com.banco.modelo.EstadoCuenta;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "AdminReportesServlet", urlPatterns = {"/admin/reportes"})
public class AdminReportesServlet extends HttpServlet {

    private final CuentaDAO cuentas = new CuentaDAO();
    private final MovimientoDAO movimientos = new MovimientoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<Cuenta> listado = cuentas.listarTodas(null);
            String numero = request.getParameter("cuenta");
            Cuenta seleccionada = null;
            if (numero != null && !numero.isEmpty()) {
                seleccionada = listado.stream().filter(c -> c.getNumeroCuenta().equals(numero))
                        .findFirst().orElse(null);
                if (seleccionada == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
            }
            request.setAttribute("cuentas", listado);
            request.setAttribute("cuentasActivas", listado.stream()
                    .filter(c -> c.getEstado() == EstadoCuenta.ACTIVA).count());
            request.setAttribute("cuentasBloqueadas", listado.stream()
                    .filter(c -> c.getEstado() == EstadoCuenta.BLOQUEADA).count());
            request.setAttribute("cuentaSeleccionada", seleccionada);
            request.setAttribute("totales", movimientos.consultarTotales());
            request.setAttribute("movimientos", seleccionada == null ? movimientos.listarGenerales()
                    : movimientos.listarPorCuenta(seleccionada.getIdCuenta()));
        } catch (SQLException e) {
            throw new ServletException("No se pudo consultar el reporte administrativo.", e);
        }
        request.getRequestDispatcher("/WEB-INF/vistas/admin/reportes.jsp").forward(request, response);
    }
}
