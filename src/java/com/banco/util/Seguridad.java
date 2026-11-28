package com.banco.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import com.banco.util.log.ControlLog;
import org.apache.logging.log4j.Logger;

/**
 * Metodos de ayuda para la seguridad del sistema.
 *
 * 1) cifrarClave(): convierte la contraseña a SHA-256 para compararla con la de la
 *    base de datos (en la tabla usuario nunca se guarda la contraseña en texto normal).
 * 2) escaparHtml(): limpia textos antes de mostrarlos en un JSP para evitar
 *    ataques XSS (que alguien escriba <script> en un campo y se ejecute).
 *
 * @author Equipo POO941
 */
public class Seguridad {

    // constructor privado porque solo tiene metodos static
    private static final Logger log = ControlLog.getLog(Seguridad.class);

    private Seguridad() {
    }

    /**
     * Cifra un texto con SHA-256 y lo devuelve en hexadecimal (64 caracteres).
     * Ejemplo: "Admin123" -> "3b612c75a7b5048a435fb6ec81e52ff9..."
     * Es el mismo valor que esta guardado en la columna usuario.clave.
     */
    public static String cifrarClave(String clave) {
        // si viene null lo tratamos como texto vacio para no tener NullPointerException
        if (clave == null) {
            clave = "";
        }
        try {
            // MessageDigest es la clase de Java que calcula el "hash"
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            // calculamos el hash de los bytes de la clave (en UTF-8 por si tiene tildes)
            byte[] bytes = md.digest(clave.getBytes(StandardCharsets.UTF_8));
            // convertimos cada byte a 2 caracteres hexadecimales
            StringBuilder hex = new StringBuilder();
            for (byte b : bytes) {
                hex.append(String.format("%02x", b));
            }
            // OJO: solo decimos que se cifro, nunca escribimos la clave en el log
            log.debug("Clave cifrada con SHA-256");
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 siempre existe en Java, asi que esto no deberia pasar nunca
            log.fatal("El algoritmo SHA-256 no esta disponible en este Java", e);
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }

    /**
     * Cambia los caracteres especiales de HTML por su codigo, para que el navegador
     * los muestre como texto y no los ejecute. Ejemplo: "<b>" -> "&lt;b&gt;"
     */
    public static String escaparHtml(String texto) {
        if (texto == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (char c : texto.toCharArray()) {
            switch (c) {
                case '<':  sb.append("&lt;");   break;
                case '>':  sb.append("&gt;");   break;
                case '&':  sb.append("&amp;");  break;
                case '"':  sb.append("&quot;"); break;
                case '\'': sb.append("&#39;");  break;
                default:   sb.append(c);
            }
        }
        return sb.toString();
    }
}
