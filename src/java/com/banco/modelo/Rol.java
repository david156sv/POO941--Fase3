package com.banco.modelo;

import com.banco.util.log.ControlLog;
import org.apache.logging.log4j.Logger;

/**
 * Los 3 roles del sistema (tabla rol de la base de datos).
 *
 * Cada rol sabe:
 *  - su etiqueta: el texto tal cual esta en la columna rol.rol ("Administrador"...)
 *  - su carpeta:  la parte de la URL que solo ese rol puede abrir ("/admin/")
 *  - su inicio:   la pagina a donde se redirige despues del login
 *
 * Asi la redireccion por rol (LoginServlet) y los permisos (RolFiltro) usan
 * los mismos datos y no hay que escribir las rutas en varios lugares.
 *
 * @author Equipo POO941
 */
public enum Rol {

    //           etiqueta en la BD   carpeta       pagina de inicio
    ADMINISTRADOR("Administrador",   "/admin/",    "/admin/inicio"),
    CAJERO       ("Cajero",          "/cajero/",   "/cajero/inicio"),
    CLIENTE      ("Cliente",         "/cliente/",  "/cliente/inicio");

    // logger (en un enum va despues de las constantes)
    private static final Logger log = ControlLog.getLog(Rol.class);

    private final String etiqueta;
    private final String carpeta;
    private final String inicio;

    // constructor del enum: guarda los 3 datos de cada rol
    Rol(String etiqueta, String carpeta, String inicio) {
        this.etiqueta = etiqueta;
        this.carpeta = carpeta;
        this.inicio = inicio;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getCarpeta() {
        return carpeta;
    }

    public String getInicio() {
        return inicio;
    }

    /**
     * Convierte el texto que viene de la base de datos ("Cajero") en el enum (CAJERO).
     * Si el texto no existe lanza un error para darnos cuenta del problema.
     */
    public static Rol desdeEtiqueta(String texto) {
        for (Rol r : values()) {
            if (r.etiqueta.equalsIgnoreCase(texto)) {
                return r;
            }
        }
        log.error("Rol no valido en la base de datos: " + texto);
        throw new IllegalArgumentException("Rol no válido: " + texto);
    }

    /**
     * Busca que rol es el dueño de una URL.
     * Ejemplo: "/cajero/inicio" -> CAJERO. Si la URL no es de ningun rol devuelve null.
     */
    public static Rol duenoDeRuta(String ruta) {
        if (ruta == null) {
            return null;
        }
        for (Rol r : values()) {
            if (ruta.startsWith(r.carpeta)) {
                return r;
            }
        }
        return null;
    }

    // en los JSP se muestra la etiqueta ("Administrador") y no el nombre (ADMINISTRADOR)
    @Override
    public String toString() {
        return etiqueta;
    }
}
