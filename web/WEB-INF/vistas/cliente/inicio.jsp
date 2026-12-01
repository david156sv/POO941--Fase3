<%--
   portada del portal del cliente.
    El ClienteServlet deja: resumen, cuentas,
    ultimosMovimientos, error.
--%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.banco.modelo.Movimiento"%>
<%@page import="com.banco.util.Seguridad"%>
<%
    List<Movimiento> ultimos = (List<Movimiento>) request.getAttribute("ultimosMovimientos");
    String error = (String) request.getAttribute("error");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <%@include file="/WEB-INF/vistas/comun/icono.jspf"%>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Inicio - Banco UDB</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/estilos.css">
</head>
<body>
<%@include file="/WEB-INF/vistas/comun/encabezado.jspf"%>
<main class="contenedor contenedor-amplio">
<%@include file="/WEB-INF/vistas/comun/menu.jspf"%>
<%@include file="/WEB-INF/vistas/comun/bienvenida.jspf"%>

<% if (error != null) { %>
    <div class="alerta alerta-error"><%= Seguridad.escaparHtml(error) %></div>
<% } %>

<% if (accesoPortal.puedeVer(PaginaPortal.CLIENTE_CUENTAS)) { %>
<section class="tarjeta">
    <h2>Resumen de su banca en línea</h2>
    <jsp:useBean id="resumen" class="com.banco.modelo.ResumenCuentas" scope="request"/>
    <div class="resumen">
        <div class="dato-resumen">
            <span class="etiqueta">Cuentas</span>
            <span class="valor"><jsp:getProperty name="resumen" property="cantidadCuentas"/></span>
        </div>
        <div class="dato-resumen">
            <span class="etiqueta">Activas</span>
            <span class="valor"><jsp:getProperty name="resumen" property="cuentasActivas"/></span>
        </div>
        <div class="dato-resumen">
            <span class="etiqueta">Saldo total</span>
            <span class="valor">$<jsp:getProperty name="resumen" property="saldoTotalTexto"/></span>
        </div>
    </div>

</section>
<% } %>

<% if (accesoPortal.puedeVer(PaginaPortal.CLIENTE_MOVIMIENTOS)) { %>
<section class="tarjeta">
    <h2>Sus últimos movimientos</h2>
    <% if (ultimos == null || ultimos.isEmpty()) { %>
        <p>Aún no tiene movimientos registrados.</p>
    <% } else { %>
    <div class="tabla-scroll">
        <table class="tabla-datos">
            <thead>
                <tr><th>Fecha</th><th>Cuenta</th><th>Tipo</th><th>Monto</th><th>Saldo</th></tr>
            </thead>
            <tbody>
            <% for (Movimiento m : ultimos) { %>
                <tr>
                    <td data-label="Fecha"><%= m.getFechaHoraTexto() %></td>
                    <td data-label="Cuenta"><%= Seguridad.escaparHtml(m.getNumeroCuenta()) %></td>
                    <td data-label="Tipo"><%= m.getTipoMovimiento() %></td>
                    <td data-label="Monto" class="saldo <%= m.getClaseMonto() %>">$<%= m.getMontoConSigno() %></td>
                    <td data-label="Saldo" class="saldo">$<%= m.getSaldoResultanteTexto() %></td>
                </tr>
            <% } %>
            </tbody>
        </table>
    </div>
    <div class="acciones">
        <a class="boton boton-claro" href="<%= request.getContextPath() %>/cliente/movimientos">Ver historial completo</a>
    </div>
    <% } %>
</section>
<% } %>
</main>
<p class="pie">Banco UDB &copy; 2026 - Su sesión se cierra sola después de 15 minutos sin actividad.</p>
</body>
</html>
