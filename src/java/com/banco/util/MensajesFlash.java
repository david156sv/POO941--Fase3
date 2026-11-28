package com.banco.util;

import java.util.HashMap;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;


public class MensajesFlash {

    public static final String MENSAJE = "flashMensaje";
    public static final String TIPO = "flashTipo";
    public static final String FORMULARIO = "flashFormulario";
    public static final String EXITO = "ok";
    public static final String ERROR = "error";

    private MensajesFlash() {
    }

    public static void exito(HttpServletRequest request, String mensaje) {
        guardar(request, EXITO, mensaje);
    }

    public static void error(HttpServletRequest request, String mensaje) {
        guardar(request, ERROR, mensaje);
    }

    private static void guardar(HttpServletRequest request, String tipo, String mensaje) {
        HttpSession sesion = request.getSession();
        sesion.setAttribute(MENSAJE, mensaje);
        sesion.setAttribute(TIPO, tipo);
    }

    /** Guarda lo que el usuario escribio para no hacerlo teclear otra vez si hay error. */
    public static void guardarFormulario(HttpServletRequest request, Map<String, String> datos) {
        request.getSession().setAttribute(FORMULARIO, new HashMap<>(datos));
    }

    /** Mueve los mensajes de la sesion al request y los elimina de la sesion. */
    public static void leer(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion == null) {
            return;
        }
        Object mensaje = sesion.getAttribute(MENSAJE);
        if (mensaje != null) {
            request.setAttribute("mensaje", mensaje);
            request.setAttribute("tipoMensaje", sesion.getAttribute(TIPO));
            sesion.removeAttribute(MENSAJE);
            sesion.removeAttribute(TIPO);
        }
        Object formulario = sesion.getAttribute(FORMULARIO);
        if (formulario != null) {
            request.setAttribute("formulario", formulario);
            sesion.removeAttribute(FORMULARIO);
        }
    }
}