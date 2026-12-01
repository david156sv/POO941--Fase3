<%--
    cajero/transferencia.jsp: formulario de transferencia asistida en ventanilla.
    Solo la ven los usuarios con rol Cajero (SesionFiltro + RolFiltro).
    Esta dentro de WEB-INF: solo se abre pasando por CajeroTransferenciaServlet.
    Validaciones: HTML5 (required, pattern) + caja.js en el navegador (cuentas activas, saldo,
    origen distinto de destino) + CajaService en el servidor.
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
    <title>Transferencias - Banco UDB</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/estilos.css">
</head>
<body>
<%@include file="/WEB-INF/vistas/comun/encabezado.jspf"%>
<main class="contenedor contenedor-amplio">
<%@include file="/WEB-INF/vistas/comun/menu.jspf"%>

<section class="tarjeta">
    <h1>Transferencia en ventanilla</h1>
    <p class="subtitulo">Mueva dinero entre dos cuentas del banco atendiendo al cliente en caja.</p>

    <% if (mensaje != null) { %>
        <div class="alerta alerta-<%= "ok".equals(tipoMensaje) ? "ok" : "error" %>">
            <%= Seguridad.escaparHtml(mensaje) %></div>
    <% } %>
    <%-- aqui caja.js muestra los errores de validacion del navegador --%>
    <div id="erroresJs" class="alerta alerta-error" style="display:none"></div>

    <form id="formCaja" data-operacion="transferencia" data-ctx="<%= request.getContextPath() %>"
          action="<%= request.getContextPath() %>/cajero/transferencia" method="post">
        <div class="form-grid">
            <div class="campo">
                <label for="origen">Cuenta origen</label>
                <input type="text" id="origen" name="origen" required
                       inputmode="numeric" pattern="[0-9]{10,20}" maxlength="20"
                       value="<%= Seguridad.escaparHtml(valor(form, "origen")) %>"
                       placeholder="Ej. 100000000002" autocomplete="off">
                <span class="ayuda" id="info-origen">Cuenta de la que sale el dinero (10 a 20 dígitos).</span>
            </div>

            <div class="campo">
                <label for="destino">Cuenta destino</label>
                <input type="text" id="destino" name="destino" required
                       inputmode="numeric" pattern="[0-9]{10,20}" maxlength="20"
                       value="<%= Seguridad.escaparHtml(valor(form, "destino")) %>"
                       placeholder="Ej. 100000000003" autocomplete="off">
                <span class="ayuda" id="info-destino">Cuenta que recibe el dinero (10 a 20 dígitos).</span>
            </div>

            <div class="campo">
                <label for="monto">Monto a transferir ($)</label>
                <input type="text" id="monto" name="monto" required
                       inputmode="decimal" pattern="[0-9]+([.,][0-9]{1,2})?" maxlength="13"
                       value="<%= Seguridad.escaparHtml(valor(form, "monto")) %>"
                       placeholder="0.00" autocomplete="off">
                <span class="ayuda">Mayor que cero, con máximo 2 decimales y sin superar el saldo de la cuenta origen.</span>
            </div>

            <div class="campo">
                <label for="descripcion">Descripción (opcional)</label>
                <input type="text" id="descripcion" name="descripcion" maxlength="100"
                       value="<%= Seguridad.escaparHtml(valor(form, "descripcion")) %>"
                       placeholder="Ej. Pago de colegiatura" autocomplete="off">
                <span class="ayuda">Se guarda en el historial de ambas cuentas.</span>
            </div>
        </div>

        <div class="acciones">
            <button type="submit">Registrar transferencia</button>
            <a class="boton boton-claro" href="<%= request.getContextPath() %>/cajero/inicio">Cancelar</a>
        </div>
    </form>

    <h2>Reglas que aplica el sistema</h2>
    <ul class="lista-reglas">
        <li>Ambas cuentas deben <strong>existir</strong> y estar <strong>Activas</strong>.</li>
        <li>Origen y destino <strong>no pueden ser la misma cuenta</strong>.</li>
        <li>El monto debe ser <strong>mayor que cero</strong> y la cuenta origen debe tener <strong>saldo suficiente</strong>.</li>
        <li>La operación es <strong>todo o nada</strong>: si algo falla, ningún saldo se modifica.</li>
        <li>Ambos movimientos quedan en el historial de los clientes, marcados como hechos en ventanilla.</li>
    </ul>
</section>
</main>
<p class="pie">Banco UDB &copy; 2026 - Su sesión se cierra sola después de 15 minutos sin actividad.</p>
<script src="<%= request.getContextPath() %>/js/caja.js"></script>
</body>
</html>
