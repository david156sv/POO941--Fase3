<%--
    403.jsp: pagina de error 403 (Acceso denegado).
    Se configura en web.xml (error-page), Tomcat la muestra en lugar de su pagina por defecto.
--%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.banco.modelo.Usuario"%>
<%@page import="com.banco.util.SesionUtil"%>
<%
    // si hay alguien logueado el enlace lo regresa a su inicio, si no, al login
    Usuario u = SesionUtil.usuarioActual(request);
    String volver = request.getContextPath() + (u != null ? u.getRol().getInicio() : "/login");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <%@include file="/WEB-INF/vistas/comun/icono.jspf"%>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Acceso denegado - Banco UDB</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/estilos.css">
</head>
<body>
    <main>
        <section class="tarjeta caja-login">
            <p class="error-codigo">403</p>
            <h1>Acceso denegado</h1>
            <p>No tiene permiso para entrar a esta página. Este intento quedó registrado.</p>
            <a href="<%= volver %>"><%= u != null ? "Ir a mi inicio" : "Ir al inicio de sesión" %></a>
        </section>
    </main>
</body>
</html>
