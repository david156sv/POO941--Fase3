<%--
    cajero/retiro.jsp: formulario de retiro en ventanilla.
    Solo la ven los usuarios con rol Cajero (SesionFiltro + RolFiltro).
    Esta dentro de WEB-INF: solo se abre pasando por CajeroRetiroServlet.
    Validaciones: HTML5 (required, pattern) + caja.js en el navegador (cuenta activa y saldo)
    + CajaService en el servidor.
--%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.Map"%>
<%@page import="com.banco.util.Seguridad"%>
<%!
    private String valor(Map<String, String> datos, String clave) {
        if (datos == null) { return ""; }
        String v = datos.get(clave);
        return v == null ? "" : v;
    }
%>
<%
    Map<String, String> form = (Map<String, String>) request.getAttribute("formulario");
    String mensaje = (String) request.getAttribute("mensaje");
    String tipoMensaje = (String) request.getAttribute("tipoMensaje");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <%@include file="/WEB-INF/vistas/comun/icono.jspf"%>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Retiros - Banco UDB</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/estilos.css">
</head>
<body>
<%@include file="/WEB-INF/vistas/comun/encabezado.jspf"%>
<main class="contenedor contenedor-amplio">
<%@include file="/WEB-INF/vistas/comun/menu.jspf"%>

<section class="tarjeta">
    <h1>Retiro en ventanilla</h1>
    <p class="subtitulo">Registre el efectivo que se entrega al cliente en caja, descontándolo de su cuenta.</p>

    <% if (mensaje != null) { %>
        <div class="alerta alerta-<%= "ok".equals(tipoMensaje) ? "ok" : "error" %>">
            <%= Seguridad.escaparHtml(mensaje) %></div>
    <% } %>
    <%-- aqui caja.js muestra los errores de validacion del navegador --%>
    <div id="erroresJs" class="alerta alerta-error" style="display:none"></div>

    <form id="formCaja" data-operacion="retiro" data-ctx="<%= request.getContextPath() %>"
          action="<%= request.getContextPath() %>/cajero/retiro" method="post">
        <div class="form-grid">
            <div class="campo">
                <label for="cuenta">Cuenta de la que se retira</label>
                <input type="text" id="cuenta" name="cuenta" required
                       inputmode="numeric" pattern="[0-9]{10,20}" maxlength="20"
                       value="<%= Seguridad.escaparHtml(valor(form, "cuenta")) %>"
                       placeholder="Ej. 100000000002" autocomplete="off">
                <span class="ayuda" id="info-cuenta">Número de cuenta de 10 a 20 dígitos.</span>
            </div>

            <div class="campo">
                <label for="monto">Monto a retirar ($)</label>
                <input type="text" id="monto" name="monto" required
                       inputmode="decimal" pattern="[0-9]+([.,][0-9]{1,2})?" maxlength="13"
                       value="<%= Seguridad.escaparHtml(valor(form, "monto")) %>"
                       placeholder="0.00" autocomplete="off">
                <span class="ayuda">Mayor que cero, con máximo 2 decimales y sin superar el saldo.</span>
            </div>

            <div class="campo">
                <label for="descripcion">Descripción (opcional)</label>
                <input type="text" id="descripcion" name="descripcion" maxlength="100"
                       value="<%= Seguridad.escaparHtml(valor(form, "descripcion")) %>"
                       placeholder="Ej. Pago de alquiler" autocomplete="off">
                <span class="ayuda">Se guarda en el historial de la cuenta.</span>
            </div>
        </div>

        <div class="acciones">
            <button type="submit">Registrar retiro</button>
            <a class="boton boton-claro" href="<%= request.getContextPath() %>/cajero/inicio">Cancelar</a>
        </div>
    </form>

    <h2>Reglas que aplica el sistema</h2>
    <ul class="lista-reglas">
        <li>La cuenta debe <strong>existir</strong> y estar <strong>Activa</strong>.</li>
        <li>El monto debe ser <strong>mayor que cero</strong> y la cuenta debe tener <strong>saldo suficiente</strong>.</li>
        <li>El retiro queda en el historial del cliente con el código del cajero que lo registró.</li>
        <li>La operación es <strong>todo o nada</strong>: si algo falla, el saldo no se modifica.</li>
    </ul>
</section>
</main>
<p class="pie">Banco UDB &copy; 2026 - Su sesión se cierra sola después de 15 minutos sin actividad.</p>
<script src="<%= request.getContextPath() %>/js/caja.js"></script>
</body>
</html>
