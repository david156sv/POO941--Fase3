<%--
    movimientos.jsp: historial de movimientos del cliente.
    Atributos del ClienteMovimientosServlet:
      movimientos, cuentas,
      cuentaSeleccionada, tipoSeleccionado, cuentaFiltrada, error, mensaje

--%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.banco.modelo.Cuenta"%>
<%@page import="com.banco.modelo.Movimiento"%>
<%@page import="com.banco.util.Seguridad"%>
<%
    List<Movimiento> movimientos = (List<Movimiento>) request.getAttribute("movimientos");
    List<Cuenta> cuentas = (List<Cuenta>) request.getAttribute("cuentas");
    Cuenta cuentaFiltrada = (Cuenta) request.getAttribute("cuentaFiltrada");
    String cuentaSel = (String) request.getAttribute("cuentaSeleccionada");
    String tipoSel = (String) request.getAttribute("tipoSeleccionado");
    String error = (String) request.getAttribute("error");
    String mensaje = (String) request.getAttribute("mensaje");
    String tipoMensaje = (String) request.getAttribute("tipoMensaje");
    if (cuentaSel == null) { cuentaSel = ""; }
    if (tipoSel == null) { tipoSel = "Todos"; }
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <%@include file="/WEB-INF/vistas/comun/icono.jspf"%>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Historial - Banco UDB</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/estilos.css">
</head>
<body>
<%@include file="/WEB-INF/vistas/comun/encabezado.jspf"%>
<main class="contenedor contenedor-amplio">
<%@include file="/WEB-INF/vistas/comun/menu.jspf"%>

<section class="tarjeta">
    <h1>Historial de movimientos</h1>
    <p class="subtitulo">
        <% if (cuentaFiltrada != null) { %>
            Cuenta <%= Seguridad.escaparHtml(cuentaFiltrada.getNumeroCuenta()) %>
            - saldo actual $<%= cuentaFiltrada.getSaldoTexto() %>
        <% } else { %>
            Movimientos de todas sus cuentas, del más reciente al más antiguo.
        <% } %>
    </p>

    <% if (error != null) { %>
        <div class="alerta alerta-error"><%= Seguridad.escaparHtml(error) %></div>
    <% } %>
    <% if (mensaje != null) { %>
        <div class="alerta alerta-<%= "ok".equals(tipoMensaje) ? "ok" : "error" %>">
            <%= Seguridad.escaparHtml(mensaje) %></div>
    <% } %>

    <%-- filtro por GET: la URL se puede guardar o compartir --%>
    <form action="<%= request.getContextPath() %>/cliente/movimientos" method="get">
        <div class="form-grid">
            <div class="campo">
                <label for="cuenta">Cuenta</label>
                <select id="cuenta" name="cuenta">
                    <option value="">Todas mis cuentas</option>
                    <% if (cuentas != null) { for (Cuenta c : cuentas) { %>
                        <option value="<%= c.getNumeroCuenta() %>"
                            <%= c.getNumeroCuenta().equals(cuentaSel) ? "selected" : "" %>>
                            <%= Seguridad.escaparHtml(c.getNumeroCuenta()) %> - <%= c.getTipoCuenta() %>
                        </option>
                    <% } } %>
                </select>
            </div>
            <div class="campo">
                <label for="tipo">Tipo de movimiento</label>
                <select id="tipo" name="tipo">
                    <% String[] tipos = {"Todos", "Depósito", "Retiro", "Transferencia"};
                       for (String t : tipos) { %>
                        <option value="<%= t %>" <%= t.equals(tipoSel) ? "selected" : "" %>><%= t %></option>
                    <% } %>
                </select>
            </div>
        </div>
        <div class="acciones">
            <button type="submit">Aplicar filtro</button>
            <a class="boton boton-claro" href="<%= request.getContextPath() %>/cliente/movimientos">Ver todo</a>
        </div>
    </form>
</section>

<section class="tarjeta">
    <h2><%= movimientos == null ? 0 : movimientos.size() %> movimiento(s)</h2>
    <% if (movimientos == null || movimientos.isEmpty()) { %>
        <p>No hay movimientos que coincidan con el filtro.</p>
    <% } else { %>
    <div class="tabla-scroll">
        <table class="tabla-datos">
            <thead>
                <tr>
                    <th>Fecha y hora</th>
                    <th>Cuenta</th>
                    <th>Tipo</th>
                    <th>Monto</th>
                    <th>Saldo resultante</th>
                    <th>Descripción</th>
                </tr>
            </thead>
            <tbody>
            <% for (Movimiento m : movimientos) { %>
                <tr>
                    <td data-label="Fecha y hora"><%= m.getFechaHoraTexto() %></td>
                    <td data-label="Cuenta"><%= Seguridad.escaparHtml(m.getNumeroCuenta()) %></td>
                    <td data-label="Tipo"><%= m.getTipoMovimiento() %></td>
                    <td data-label="Monto" class="saldo <%= m.getClaseMonto() %>">
                        $<%= m.getMontoConSigno() %>
                    </td>
                    <td data-label="Saldo resultante" class="saldo">$<%= m.getSaldoResultanteTexto() %></td>
                    <td data-label="Descripción"><%= Seguridad.escaparHtml(m.getDescripcion()) %></td>
                </tr>
            <% } %>
            </tbody>
        </table>
    </div>
    <p class="subtitulo">
        <span class="monto-entrada">Verde (+)</span> = dinero que entró ·
        <span class="monto-salida">Rojo (-)</span> = dinero que salió.
    </p>
    <% } %>
</section>
</main>
<p class="pie">Banco UDB &copy; 2026 - Su sesión se cierra sola después de 15 minutos sin actividad.</p>
</body>
</html>
