<%--
    login.jsp: VISTA de la pantalla de inicio de sesion (la V de MVC).

    Esta dentro de WEB-INF, asi que no se puede abrir escribiendo su URL:
    siempre se llega por el LoginServlet (/login), que le pasa estos datos:
      - request "error"   : mensaje de error (correo o clave incorrectos, etc.)
      - request "mensaje" : mensaje bueno (cerro sesion correctamente)
      - request "correo"  : el correo que ya habia escrito (para no volver a escribirlo)
    El formulario envia dos campos: correo y clave (la contraseña del usuario).
--%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%-- importamos la clase Seguridad para limpiar los textos antes de mostrarlos --%>
<%@page import="com.banco.util.Seguridad"%>
<%
    // leemos los datos que dejo el servlet (pueden venir null)
    String error = (String) request.getAttribute("error");
    String mensaje = (String) request.getAttribute("mensaje");
    String correo = (String) request.getAttribute("correo");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <%@include file="/WEB-INF/vistas/comun/icono.jspf"%>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Iniciar sesión - Banco UDB</title>
    <%-- getContextPath() = /BancoUDBWeb, asi la ruta del CSS funciona desde cualquier URL --%>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/estilos.css">
</head>
<body>
    <main>
        <section class="tarjeta caja-login">
            
       <div class="logo-container">
        <img src="<%= request.getContextPath() %>/img/logo.png" alt="Logo Banco UDB" class="logo-login">
    </div>
            
            <h1>Iniciar sesión</h1>

            <%-- si hay error lo mostramos en rojo --%>
            <% if (error != null) { %>
                <div class="alerta alerta-error"><%= Seguridad.escaparHtml(error) %></div>
            <% } %>

            <%-- si hay mensaje bueno lo mostramos en verde --%>
            <% if (mensaje != null) { %>
                <div class="alerta alerta-ok"><%= Seguridad.escaparHtml(mensaje) %></div>
            <% } %>

            <%-- el formulario se envia por POST al LoginServlet (/login) --%>
            <%-- POST: la contraseña no aparece en la URL ni en el historial --%>
            <form action="<%= request.getContextPath() %>/login" method="post">
                <div class="campo">
                    <label for="correo">Correo electrónico</label>
                    <%-- required = el navegador no deja enviar el formulario vacio --%>
                    <%-- el correo que ya se habia escrito se limpia con escaparHtml (evita XSS) --%>
                    <input type="email" id="correo" name="correo" maxlength="100" required autofocus
                           value="<%= Seguridad.escaparHtml(correo) %>" placeholder="usuario@correo.com">
                </div>
                <div class="campo">
                    <%-- campo clave: name="clave" es el nombre que lee el LoginServlet --%>
                    <%-- type="password" muestra puntos en lugar de las letras --%>
                    <%-- por seguridad la clave nunca se vuelve a llenar si hay un error --%>
                    <label for="Clave">Contraseña</label>
                    <input type="password" id="clave" name="clave" maxlength="50" required
                           placeholder="Contraseña">
                </div>
                <button type="submit">Ingresar</button>
            </form>
        </section>
    </main>
</body>
</html>
