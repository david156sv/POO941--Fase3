<%--
    transferencia.jsp: formulario de transferencia del cliente..
--%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="java.util.Map"%>
<%@page import="com.banco.modelo.Cuenta"%>
<%@page import="com.banco.util.Seguridad"%>
<%!
    private String valor(Map<String, String> datos, String clave) {
        if (datos == null) { return ""; }
        String v = datos.get(clave);
        return v == null ? "" : v;
    }
%>
<%
    List<Cuenta> cuentas = (List<Cuenta>) request.getAttribute("cuentas");
    Map<String, String> form = (Map<String, String>) request.getAttribute("formulario");
    String error = (String) request.getAttribute("error");
    String mensaje = (String) request.getAttribute("mensaje");
    String tipoMensaje = (String) request.getAttribute("tipoMensaje");
    boolean sinCuentas = (cuentas == null || cuentas.isEmpty());
    String origenPrevio = valor(form, "origen");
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
    <h1>Transferir dinero</h1>
    <p class="subtitulo">
        Puede transferir entre sus propias cuentas o a la cuenta de otro cliente del banco.
    </p>

    <% if (error != null) { %>
        <div class="alerta alerta-error"><%= Seguridad.escaparHtml(error) %></div>
    <% } %>
    <% if (mensaje != null) { %>
        <div class="alerta alerta-<%= "ok".equals(tipoMensaje) ? "ok" : "error" %>">
            <%= Seguridad.escaparHtml(mensaje) %></div>
    <% } %>

    <% if (sinCuentas) { %>
        <div class="alerta alerta-error">
            No tiene cuentas <strong>Activas</strong> para transferir.
            <% if (accesoPortal.puedeVer(PaginaPortal.CLIENTE_CUENTAS)) { %>
                Consulte el estado de sus cuentas en <a class="enlace" href="<%= request.getContextPath() %>/cliente/cuentas">Mis cuentas</a>.
            <% } %>
        </div>
    <% } else { %>

    <form action="<%= request.getContextPath() %>/cliente/transferencia" method="post">
        <div class="form-grid">
            <div class="campo">
                <label for="origen">Cuenta origen (suya)</label>
                <select id="origen" name="origen" required>
                    <% for (Cuenta c : cuentas) { %>
                        <option value="<%= c.getNumeroCuenta() %>"
                            <%= c.getNumeroCuenta().equals(origenPrevio) ? "selected" : "" %>>
                            <%= Seguridad.escaparHtml(c.getEtiquetaCombo()) %>
                        </option>
                    <% } %>
                </select>
                <span class="ayuda">Solo se listan sus cuentas Activas, con su saldo disponible.</span>
            </div>

            <div class="campo">
                <label for="destino">Cuenta destino</label>
                <input type="text" id="destino" name="destino" required
                       inputmode="numeric" pattern="[0-9]{10,20}" maxlength="20"
                       value="<%= Seguridad.escaparHtml(valor(form, "destino")) %>"
                       placeholder="Ej. 100000000003">
                <span class="ayuda">Número de cuenta de 10 a 20 dígitos (propia o de un tercero).</span>
            </div>

            <div class="campo">
                <label for="monto">Monto a transferir ($)</label>
                <input type="number" id="monto" name="monto" required
                       step="0.01" min="0.01" max="9999999999.99"
                       value="<%= Seguridad.escaparHtml(valor(form, "monto")) %>"
                       placeholder="0.00">
                <span class="ayuda">Mayor que cero, con máximo 2 decimales.</span>
            </div>

            <div class="campo">
                <label for="descripcion">Descripción (opcional)</label>
                <input type="text" id="descripcion" name="descripcion" maxlength="150"
                       value="<%= Seguridad.escaparHtml(valor(form, "descripcion")) %>"
                       placeholder="Ej. Pago de colegiatura">
                <span class="ayuda">Se guarda en el historial de ambas cuentas.</span>
            </div>
        </div>

        <div class="acciones">
            <button type="submit">Transferir</button>
            <a class="boton boton-claro" href="<%= request.getContextPath() + (accesoPortal.puedeVer(PaginaPortal.CLIENTE_CUENTAS)
                    ? PaginaPortal.CLIENTE_CUENTAS.getRuta() : PaginaPortal.CLIENTE_INICIO.getRuta()) %>">Cancelar</a>
        </div>
    </form>

    <h2>Reglas que aplica el sistema</h2>
    <ul class="lista-reglas">
        <li>La cuenta origen debe ser <strong>suya</strong> y estar <strong>Activa</strong>.</li>
        <li>La cuenta destino debe <strong>existir</strong> y estar <strong>Activa</strong>.</li>
        <li>El monto debe ser <strong>mayor que cero</strong> y su cuenta debe tener <strong>saldo suficiente</strong>.</li>
        <li>Origen y destino no pueden ser la misma cuenta.</li>
        <li>La operación es <strong>todo o nada</strong>: si algo falla, ningún saldo se modifica.</li>
    </ul>
    <% } %>
</section>
</main>
<p class="pie">Banco UDB &copy; 2026 - Su sesión se cierra sola después de 15 minutos sin actividad.</p>
</body>
</html>
