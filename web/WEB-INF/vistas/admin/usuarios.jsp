<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List,com.banco.modelo.Usuario"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <%@include file="/WEB-INF/vistas/comun/icono.jspf"%>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Usuarios - Banco UDB</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/estilos.css">
</head>
<body>
<%@include file="/WEB-INF/vistas/comun/encabezado.jspf"%>
<main class="contenedor contenedor-amplio">
<%@include file="/WEB-INF/vistas/comun/menu.jspf"%>
<%@include file="mensaje.jspf"%>
<%
    List<Usuario> usuarios = (List<Usuario>) request.getAttribute("usuarios");
    Usuario editado = (Usuario) request.getAttribute("usuarioEditado");
%>
<% if ("1".equals(request.getParameter("nuevo"))) {
    Usuario datosFormulario = new Usuario();
    datosFormulario.setEstado(EstadoUsuario.ACTIVO);
    boolean elegirRol = true;
    boolean mostrarClave = true;
%>
<section class="tarjeta" id="nuevo-usuario">
    <h2>Registrar usuario</h2>
    <form method="post" action="<%= request.getContextPath() %>/admin/usuarios">
        <input type="hidden" name="adminCsrf" value="<%= Seguridad.escaparHtml((String) request.getAttribute("adminCsrf")) %>">
        <input type="hidden" name="accion" value="registrar">
        <%@include file="datos-usuario.jspf"%>
        <div class="acciones">
            <button type="submit">Crear usuario</button>
            <a class="enlace" href="<%= request.getContextPath() %>/admin/usuarios">Cancelar</a>
        </div>
    </form>
</section>
<% } %>
<% if (editado != null) { %>
<section class="tarjeta" id="permisos">
    <h2>Permisos de <%= Seguridad.escaparHtml(editado.getNombreCompleto()) %></h2>
    <p><%= editado.getRol() %> · <%= Seguridad.escaparHtml(editado.getCorreo()) %></p>
    <p class="subtitulo">Los cambios se aplican en la siguiente solicitud, incluso si el usuario ya inició sesión.</p>
    <form method="post" action="<%= request.getContextPath() %>/admin/usuarios">
        <input type="hidden" name="adminCsrf" value="<%= Seguridad.escaparHtml((String) request.getAttribute("adminCsrf")) %>">
        <input type="hidden" name="idUsuario" value="<%= editado.getIdUsuario() %>">
        <fieldset class="permisos-paginas">
            <legend>Páginas del rol</legend>
            <% for (PaginaPortal pagina : PaginaPortal.para(editado.getRol())) { %>
                <label>
                    <input type="checkbox" name="pagina" value="<%= pagina.name() %>"
                        <%= editado.puedeVer(pagina) ? "checked" : "" %>
                        <%= pagina.isConfigurable() ? "" : "disabled" %>>
                    <%= pagina.getEtiqueta() %><%= pagina.isConfigurable() ? "" : " (siempre disponible)" %>
                </label>
            <% } %>
        </fieldset>
        <div class="acciones">
            <button type="submit" name="accion" value="guardar">Guardar permisos</button>
            <button type="submit" name="accion" value="predeterminados">Restablecer permisos del rol</button>
            <a class="enlace" href="<%= request.getContextPath() %>/admin/usuarios">Cerrar edición</a>
        </div>
    </form>
</section>
<% } %>
<section class="tarjeta">
    <h1>Gestión de usuarios</h1>
    <div class="acciones">
        <a class="boton" href="<%= request.getContextPath() %>/admin/usuarios?nuevo=1#nuevo-usuario">Nuevo usuario</a>
    </div>
    <div class="tabla-scroll">
        <table class="tabla-datos">
            <thead><tr>
                <th scope="col">Usuario</th><th scope="col">Correo</th>
                <th scope="col">Rol</th><th scope="col">Estado</th>
                <th scope="col">Acceso</th><th scope="col">Acciones</th>
            </tr></thead>
            <tbody>
                <% for (Usuario usuario : usuarios) { %>
                <tr>
                    <td data-label="Usuario"><%= Seguridad.escaparHtml(usuario.getNombreCompleto()) %></td>
                    <td data-label="Correo"><%= Seguridad.escaparHtml(usuario.getCorreo()) %></td>
                    <td data-label="Rol"><%= usuario.getRol() %></td>
                    <td data-label="Estado"><%= usuario.getEstado() %></td>
                    <td data-label="Acceso"><%= usuario.getPermisosPaginas() == null ? "Predeterminado" : "Personalizado" %></td>
                    <td data-label="Acciones">
                        <a class="enlace" href="<%= request.getContextPath() %>/admin/usuarios?editar=<%= usuario.getIdUsuario() %>#permisos">Editar permisos</a>
                    </td>
                </tr>
                <% } %>
            </tbody>
        </table>
    </div>
</section>
</main>
<p class="pie">Banco UDB &copy; 2026</p>
</body>
</html>
