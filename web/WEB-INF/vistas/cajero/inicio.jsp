<%--
    cajero/inicio.jsp: pagina de bienvenida despues de iniciar sesion.
    Solo la ven los usuarios de este rol: los filtros SesionFiltro y RolFiltro
    revisan la sesion y el rol antes de que el servlet muestre esta vista.
    Esta dentro de WEB-INF, asi que no se puede abrir directo por URL.
--%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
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
    <%-- encabezado con el nombre del usuario y el boton de cerrar sesion --%>
    <%@include file="/WEB-INF/vistas/comun/encabezado.jspf"%>

    <main class="contenedor contenedor-amplio">
        <%-- Navegación según los permisos del cajero. --%>
        <%@include file="/WEB-INF/vistas/comun/menu.jspf"%>

        <%-- tarjeta de bienvenida con el nombre y los datos del usuario --%>
        <%@include file="/WEB-INF/vistas/comun/bienvenida.jspf"%>

    </main>

    <p class="pie">Banco UDB &copy; 2026 - Su sesión se cierra sola después de 15 minutos sin actividad.</p>
</body>
</html>
