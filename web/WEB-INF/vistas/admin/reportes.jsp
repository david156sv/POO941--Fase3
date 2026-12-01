<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,com.banco.modelo.Cuenta,com.banco.modelo.Movimiento,com.banco.modelo.TotalesMovimientos"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <%@include file="/WEB-INF/vistas/comun/icono.jspf"%>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Reportes - Banco UDB</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/estilos.css">
</head>
<body>
<%@include file="/WEB-INF/vistas/comun/encabezado.jspf"%>
<main class="contenedor contenedor-amplio">
<%@include file="/WEB-INF/vistas/comun/menu.jspf"%>
<%
    List<Cuenta> cuentas = (List<Cuenta>) request.getAttribute("cuentas");
    List<Movimiento> movimientos = (List<Movimiento>) request.getAttribute("movimientos");
    Cuenta seleccionada = (Cuenta) request.getAttribute("cuentaSeleccionada");
%>
<jsp:useBean id="totales" type="com.banco.modelo.TotalesMovimientos" scope="request"/>
<section class="tarjeta">
    <h1>Reportes del banco</h1>
    <div class="resumen">
        <div class="dato-resumen">
            <span class="etiqueta">Cuentas activas</span>
            <% if (accesoPortal.puedeVer(PaginaPortal.ADMIN_CUENTAS)) { %>
            <a class="valor enlace" href="<%= request.getContextPath() %>/admin/cuentas?estado=ACTIVA"><%= request.getAttribute("cuentasActivas") %></a>
            <% } else { %>
                <span class="valor"><%= request.getAttribute("cuentasActivas") %></span>
            <% } %>
        </div>
        <div class="dato-resumen">
            <span class="etiqueta">Cuentas bloqueadas</span>
            <% if (accesoPortal.puedeVer(PaginaPortal.ADMIN_CUENTAS)) { %>
            <a class="valor enlace" href="<%= request.getContextPath() %>/admin/cuentas?estado=BLOQUEADA"><%= request.getAttribute("cuentasBloqueadas") %></a>
            <% } else { %>
                <span class="valor"><%= request.getAttribute("cuentasBloqueadas") %></span>
            <% } %>
        </div>
    </div>
    <h2>Totales de movimientos del banco</h2>
    <div class="resumen">
        <div class="dato-resumen"><span class="etiqueta">Depositado</span><span class="valor">$<%= totales.getDepositado().toPlainString() %></span></div>
        <div class="dato-resumen"><span class="etiqueta">Retirado</span><span class="valor">$<%= totales.getRetirado().toPlainString() %></span></div>
        <div class="dato-resumen"><span class="etiqueta">Transferido</span><span class="valor">$<%= totales.getTransferido().toPlainString() %></span></div>
    </div>
    <p class="subtitulo">El total transferido se calcula a partir de las salidas de origen. Cada transferencia se suma una vez.</p>
</section>
<section class="tarjeta">
    <h2>Historial de movimientos</h2>
    <form method="get" action="<%= request.getContextPath() %>/admin/reportes">
        <div class="campo">
            <label for="cuenta">Cuenta del historial</label>
            <select id="cuenta" name="cuenta">
                <option value="">Todas las cuentas</option>
                <% for (Cuenta cuenta : cuentas) { %>
                <option value="<%= Seguridad.escaparHtml(cuenta.getNumeroCuenta()) %>" <%= cuenta == seleccionada ? "selected" : "" %>>
                    <%= Seguridad.escaparHtml(cuenta.getNumeroCuenta() + " — " + cuenta.getNombreTitular()) %>
                </option>
                <% } %>
            </select>
        </div>
        <div class="acciones"><button type="submit">Consultar historial</button></div>
    </form>
    <% if (movimientos.isEmpty()) { %>
        <p>No se encontraron movimientos.</p>
    <% } else { %>
    <div class="tabla-scroll admin-tabla">
        <table class="tabla-datos">
            <thead><tr>
                <th scope="col">Fecha</th><th scope="col">Cuenta</th><th scope="col">Tipo</th>
                <th scope="col">Descripción</th><th scope="col">Monto</th><th scope="col">Saldo resultante</th>
            </tr></thead>
            <tbody>
                <% for (Movimiento movimiento : movimientos) { %>
                <tr>
                    <td data-label="Fecha"><%= movimiento.getFechaHoraTexto() %></td>
                    <td data-label="Cuenta"><%= Seguridad.escaparHtml(movimiento.getNumeroCuenta()) %></td>
                    <td data-label="Tipo"><%= movimiento.getTipoMovimiento() %></td>
                    <td data-label="Descripción"><%= Seguridad.escaparHtml(movimiento.getDescripcion()) %></td>
                    <td data-label="Monto" class="<%= movimiento.getClaseMonto() %>"><%= movimiento.getSigno() %>$<%= movimiento.getMontoTexto() %></td>
                    <td data-label="Saldo resultante" class="saldo">$<%= movimiento.getSaldoResultanteTexto() %></td>
                </tr>
                <% } %>
            </tbody>
        </table>
    </div>
    <% } %>
</section>
</main>
<p class="pie">Banco UDB &copy; 2026</p>
</body>
</html>
