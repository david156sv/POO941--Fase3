package com.banco.filtro;

import com.banco.util.SesionUtil;
import com.banco.util.log.ControlLog;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.apache.logging.log4j.Logger;

/**
 * FILTRO 1 de seguridad: revisa que el usuario haya iniciado sesion.
 *
 * Un filtro se ejecuta ANTES que el servlet. En web.xml esta configurado para
 * las URL /admin/*, /cajero/* y /cliente/* (las paginas privadas).
 *
 *  - Si NO hay usuario en la sesion -> lo manda al login (no llega al servlet).
 *  - Si SI hay usuario -> deja pasar la peticion al siguiente filtro (RolFiltro).
 *
 * Tambien le dice al navegador que no guarde estas paginas en cache, para que
 * despues de cerrar sesion el boton "Atras" no muestre la pagina privada.
 *
 * @author Equipo POO941
 */
public class SesionFiltro implements Filter {

    private static final Logger log = ControlLog.getLog(SesionFiltro.class);

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        // convertimos a las versiones HTTP para usar sesion, redirect, headers, etc.
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        // cabeceras para que el navegador NO guarde la pagina en cache
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");     // navegadores viejos
        response.setDateHeader("Expires", 0);         // fecha de vencimiento ya pasada

        // ¿hay un usuario logueado?
        if (SesionUtil.usuarioActual(request) == null) {

            // si el navegador mando una cookie de sesion pero ya no es valida,
            // es porque la sesion expiro (paso el tiempo configurado en web.xml)
            boolean expiro = request.getRequestedSessionId() != null
                    && !request.isRequestedSessionIdValid();

            String aviso = expiro ? "?expirada=1" : "?requerido=1";
            if (expiro) {
                log.info("Sesion expirada al pedir " + request.getServletPath());
            } else {
                log.warn("Intento de entrar sin sesion a " + request.getServletPath());
            }
            response.sendRedirect(request.getContextPath() + "/login" + aviso);
            return;   // IMPORTANTE: no seguimos, la peticion no llega al servlet
        }

        log.debug("Sesion valida para " + request.getServletPath());
        // todo bien: seguimos con el siguiente filtro o el servlet
        chain.doFilter(request, response);
    }
}
