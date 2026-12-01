<%--
    consulta de saldos del cliente logueado.
    La pasa el ClienteCuentasServlet con los atributos:
      cuentas, resumen, error, mensaje
    Solo muestra cuentas cuyo id_usuario es el de la sesion.
--%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.banco.modelo.Cuenta"%>
<%@page import="com.banco.util.Seguridad"%>
<%
    List<Cuenta> cuentas = (List<Cuenta>) request.getAttribute("cuentas");
    String error = (String) request.getAttribute("error");
    String mensaje = (String) request.getAttribute("mensaje");
    String tipoMensaje = (String) request.getAttribute("tipoMensaje");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <%@include file="/WEB-INF/vistas/comun/icono.jspf"%>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Mis cuentas - Banco UDB</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/estilos.css">
</head>
<body>
<%@include file="/WEB-INF/vistas/comun/encabezado.jspf"%>
<main class="contenedor contenedor-amplio">
<%@include file="/WEB-INF/vistas/comun/menu.jspf"%>

<section class="tarjeta">
    <h1>Mis cuentas</h1>
    <p class="subtitulo">Consulta de saldos de las cuentas a su nombre.</p>

    <% if (error != null) { %>
        <div class="alerta alerta-error"><%= Seguridad.escaparHtml(error) %></div>
    <% } %>
    <% if (mensaje != null) { %>
        <div class="alerta alerta-<%= "ok".equals(tipoMensaje) ? "ok" : "error" %>">
            <%= Seguridad.escaparHtml(mensaje) %></div>
    <% } %>

    <%-- JavaBean leido con jsp:useBean / jsp:getProperty --%>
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

    <% if (cuentas == null || cuentas.isEmpty()) { %>
        <p>No tiene cuentas registradas a su nombre. Contacte a una agencia.</p>
    <% } else { %>
    <div class="tabla-scroll">
        <table class="tabla-datos">
            <thead>
                <tr>
                    <th>Número de cuenta</th>
                    <th>Tipo</th>
                    <th>Saldo</th>
                    <th>Apertura</th>
                    <th>Estado</th>
                    <% if (accesoPortal.puedeVer(PaginaPortal.CLIENTE_MOVIMIENTOS)) { %>
                        <th>Acciones</th>
                    <% } %>
                </tr>
            </thead>
            <tbody>
            <% for (Cuenta c : cuentas) { %>
                <tr>
                    <td data-label="Número de cuenta"><%= Seguridad.escaparHtml(c.getNumeroCuenta()) %></td>
                    <td data-label="Tipo"><%= c.getTipoCuenta() %></td>
                    <td data-label="Saldo" class="saldo">$<%= c.getSaldoTexto() %></td>
                    <td data-label="Apertura"><%= c.getFechaAperturaTexto() %></td>
                    <td data-label="Estado">
                        <span class="badge <%= c.getClaseEstado() %>"><%= c.getEstado() %></span>
                    </td>
                    <% if (accesoPortal.puedeVer(PaginaPortal.CLIENTE_MOVIMIENTOS)) { %>
                    <td data-label="Acciones">
                        <a class="enlace" href="<%= request.getContextPath() %>/cliente/movimientos?cuenta=<%= c.getNumeroCuenta() %>">Ver movimientos</a>
                    </td>
                    <% } %>
                </tr>
            <% } %>
            </tbody>
        </table>
    </div>
    <% if (accesoPortal.puedeVer(PaginaPortal.CLIENTE_TRANSFERENCIA)) { %>
    <p class="subtitulo">Solo las cuentas <strong>Activas</strong> pueden enviar o recibir transferencias.</p>
    <div class="acciones">
        <a class="boton" href="<%= request.getContextPath() %>/cliente/transferencia">Hacer una transferencia</a>
    </div>
    <% } %>
    <% } %>
</section>
</main>
<p class="pie">Banco UDB &copy; 2026 - Su sesión se cierra sola después de 15 minutos sin actividad.</p>
</body>
</html>
