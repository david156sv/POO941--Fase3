<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,com.banco.modelo.Cuenta,com.banco.modelo.Usuario,com.banco.modelo.EstadoCuenta,com.banco.modelo.EstadoUsuario,com.banco.modelo.TipoCuenta"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <%@include file="/WEB-INF/vistas/comun/icono.jspf"%>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Cuentas - Banco UDB</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/estilos.css">
</head>
<body>
<%@include file="/WEB-INF/vistas/comun/encabezado.jspf"%>
<main class="contenedor contenedor-amplio">
<%@include file="/WEB-INF/vistas/comun/menu.jspf"%>
<%@include file="mensaje.jspf"%>
<%
    List<Cuenta> cuentas = (List<Cuenta>) request.getAttribute("cuentas");
    List<Usuario> clientes = (List<Usuario>) request.getAttribute("clientes");
    EstadoCuenta filtro = (EstadoCuenta) request.getAttribute("estadoSeleccionado");
    boolean hayClientesActivos = clientes.stream().anyMatch(u -> u.getEstado() == EstadoUsuario.ACTIVO);
%>
<section class="tarjeta">
    <h1>Cuentas bancarias</h1>
    <form method="get" action="<%= request.getContextPath() %>/admin/cuentas">
        <div class="campo">
            <label for="filtroEstado">Filtrar por estado</label>
            <select id="filtroEstado" name="estado">
                <option value="">Todas las cuentas</option>
                <% for (EstadoCuenta estado : EstadoCuenta.values()) { %>
                    <option value="<%= estado.name() %>" <%= estado == filtro ? "selected" : "" %>><%= estado %></option>
                <% } %>
            </select>
        </div>
        <div class="acciones"><button type="submit">Aplicar filtro</button></div>
    </form>
    <% if (cuentas.isEmpty()) { %>
        <p>No hay cuentas para el estado seleccionado.</p>
    <% } else { %>
    <div class="tabla-scroll admin-tabla">
        <table class="tabla-datos">
            <thead><tr>
                <th scope="col">Cuenta</th><th scope="col">Titular</th><th scope="col">Tipo</th>
                <th scope="col">Saldo</th><th scope="col">Apertura</th><th scope="col">Estado</th>
            </tr></thead>
            <tbody>
                <% for (Cuenta cuenta : cuentas) { %>
                <tr>
                    <td data-label="Cuenta"><%= Seguridad.escaparHtml(cuenta.getNumeroCuenta()) %></td>
                    <td data-label="Titular"><%= Seguridad.escaparHtml(cuenta.getNombreTitular()) %></td>
                    <td data-label="Tipo"><%= cuenta.getTipoCuenta() %></td>
                    <td data-label="Saldo" class="saldo">$<%= cuenta.getSaldoTexto() %></td>
                    <td data-label="Apertura"><%= cuenta.getFechaAperturaTexto() %></td>
                    <td data-label="Estado">
                        <form class="admin-estado" method="post" action="<%= request.getContextPath() %>/admin/cuentas">
                            <input type="hidden" name="adminCsrf" value="<%= Seguridad.escaparHtml((String) request.getAttribute("adminCsrf")) %>">
                            <input type="hidden" name="accion" value="estado">
                            <input type="hidden" name="idCuenta" value="<%= cuenta.getIdCuenta() %>">
                            <select name="estado" aria-label="Estado de la cuenta <%= Seguridad.escaparHtml(cuenta.getNumeroCuenta()) %>">
                                <% for (EstadoCuenta estado : EstadoCuenta.values()) { %>
                    <option value="<%= estado.name() %>" <%= estado == cuenta.getEstado() ? "selected" : "" %>><%= estado %></option>
                <% } %>
                            </select>
                            <button type="submit">Guardar</button>
                        </form>
                    </td>
                </tr>
                <% } %>
            </tbody>
        </table>
    </div>
    <% } %>
</section>
<section class="tarjeta">
    <h2>Abrir cuenta</h2>
    <% if (!hayClientesActivos) { %>
        <p>Debe haber un cliente activo para abrir una cuenta.
        <% if (accesoPortal.puedeVer(PaginaPortal.ADMIN_CLIENTES)) { %>
            <a class="enlace" href="<%= request.getContextPath() %>/admin/clientes">Ver clientes</a>
        <% } %>
        </p>
    <% } else { %>
    <form method="post" action="<%= request.getContextPath() %>/admin/cuentas">
        <input type="hidden" name="adminCsrf" value="<%= Seguridad.escaparHtml((String) request.getAttribute("adminCsrf")) %>">
        <input type="hidden" name="accion" value="abrir">
        <div class="form-grid">
            <div class="campo">
                <label for="idUsuario">Cliente activo</label>
                <select id="idUsuario" name="idUsuario" required>
                    <option value="">Seleccione un cliente</option>
                    <% for (Usuario cliente : clientes) {
                        if (cliente.getEstado() == EstadoUsuario.ACTIVO) { %>
                            <option value="<%= cliente.getIdUsuario() %>"><%= Seguridad.escaparHtml(cliente.getNombreCompleto() + " (" + cliente.getCodigoUsuario() + ")") %></option>
                    <%  }
                    } %>
                </select>
            </div>
            <div class="campo">
                <label for="numero">Número de cuenta</label>
                <input id="numero" name="numero" required inputmode="numeric" pattern="[0-9]{10,20}" maxlength="20" aria-describedby="ayudaNumero">
                <small id="ayudaNumero" class="ayuda">De 10 a 20 dígitos. La cuenta se abre con saldo de $0.00.</small>
            </div>
            <div class="campo">
                <label for="tipo">Tipo de cuenta</label>
                <select id="tipo" name="tipo" required>
                    <% for (TipoCuenta tipo : TipoCuenta.values()) { %>
                    <option value="<%= tipo.name() %>" <%= tipo == TipoCuenta.AHORRO ? "selected" : "" %>><%= tipo %></option>
                <% } %>
                </select>
            </div>
        </div>
        <div class="acciones"><button type="submit">Abrir cuenta</button></div>
    </form>
    <% } %>
</section>
</main>
<p class="pie">Banco UDB &copy; 2026</p>
</body>
</html>
