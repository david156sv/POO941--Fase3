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
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Inicio - Banco UDB</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/estilos.css">
</head>
<body>
    <%-- encabezado con el nombre del usuario y el boton de cerrar sesion --%>
    <%@include file="/WEB-INF/vistas/comun/encabezado.jspf"%>

    <main class="contenedor contenedor-amplio">
        <%-- menu de navegacion del cajero --%>
        <%@include file="/WEB-INF/vistas/comun/menuCajero.jspf"%>

        <%-- tarjeta de bienvenida con el nombre y los datos del usuario --%>
        <%@include file="/WEB-INF/vistas/comun/bienvenida.jspf"%>

        <section class="tarjeta">
            <h2>Opciones disponibles</h2>
            <ul>
                <li><strong><a class="enlace" href="<%= request.getContextPath() %>/cajero/deposito">Depósitos</a>:</strong> Registrar depósitos en ventanilla.</li>
                <li><strong><a class="enlace" href="<%= request.getContextPath() %>/cajero/retiro">Retiros</a>:</strong> Registrar retiros en ventanilla.</li>
                <li><strong><a class="enlace" href="<%= request.getContextPath() %>/cajero/transferencia">Transferencias</a>:</strong> Transferencias asistidas entre cuentas en ventanilla.</li>
                <li><strong>Consulta de cuentas:</strong> Consultar saldos de los clientes (próximamente).</li>
            </ul>
        </section>
    </main>

    <p class="pie">Banco UDB &copy; 2026 - Su sesión se cierra sola después de 15 minutos sin actividad.</p>
</body>
</html>
