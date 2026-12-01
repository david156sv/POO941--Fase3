<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,com.banco.modelo.Usuario,com.banco.modelo.EstadoUsuario"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <%@include file="/WEB-INF/vistas/comun/icono.jspf"%>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Clientes - Banco UDB</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/estilos.css">
</head>
<body>
<%@include file="/WEB-INF/vistas/comun/encabezado.jspf"%>
<main class="contenedor contenedor-amplio">
<%@include file="/WEB-INF/vistas/comun/menu.jspf"%>
<%@include file="mensaje.jspf"%>
<%
    List<Usuario> clientes = (List<Usuario>) request.getAttribute("clientes");
    Usuario editado = (Usuario) request.getAttribute("clienteEditado");
    boolean editar = editado != null;
    if (!editar) {
        editado = new Usuario();
        editado.setEstado(EstadoUsuario.ACTIVO);
    }
%>
<section class="tarjeta">
    <h1>Clientes</h1>
    <% if (clientes.isEmpty()) { %>
        <p>Aún no hay clientes registrados.</p>
    <% } else { %>
    <div class="tabla-scroll">
        <table class="tabla-datos">
            <thead><tr>
                <th scope="col">Código</th><th scope="col">DUI</th><th scope="col">Nombre</th>
                <th scope="col">Correo</th><th scope="col">Estado</th><th scope="col">Acciones</th>
            </tr></thead>
            <tbody>
                <% for (Usuario cliente : clientes) { %>
                <tr>
                    <td data-label="Código"><%= Seguridad.escaparHtml(cliente.getCodigoUsuario()) %></td>
                    <td data-label="DUI"><%= Seguridad.escaparHtml(cliente.getDui()) %></td>
                    <td data-label="Nombre"><%= Seguridad.escaparHtml(cliente.getNombreCompleto()) %></td>
                    <td data-label="Correo"><%= Seguridad.escaparHtml(cliente.getCorreo()) %></td>
                    <td data-label="Estado"><%= cliente.getEstado() %></td>
                    <td data-label="Acciones"><a class="enlace" href="<%= request.getContextPath() %>/admin/clientes?editar=<%= cliente.getIdUsuario() %>#form-cliente">Editar</a></td>
                </tr>
                <% } %>
            </tbody>
        </table>
    </div>
    <% } %>
</section>
<section class="tarjeta" id="form-cliente">
    <h2><%= editar ? "Editar cliente" : "Registrar cliente" %></h2>
    <form method="post" action="<%= request.getContextPath() %>/admin/clientes">
        <input type="hidden" name="adminCsrf" value="<%= Seguridad.escaparHtml((String) request.getAttribute("adminCsrf")) %>">
        <% if (editar) { %>
            <input type="hidden" name="idUsuario" value="<%= editado.getIdUsuario() %>">
        <% } %>
        <%
            Usuario datosFormulario = editado;
            boolean elegirRol = false;
            boolean mostrarClave = !editar;
        %>
        <%@include file="datos-usuario.jspf"%>
        <div class="acciones">
            <button type="submit">Guardar cliente</button>
            <% if (editar) { %>
                <a class="enlace" href="<%= request.getContextPath() %>/admin/clientes#form-cliente">Cancelar edición</a>
            <% } %>
        </div>
    </form>
</section>
</main>
<p class="pie">Banco UDB &copy; 2026</p>
</body>
</html>
