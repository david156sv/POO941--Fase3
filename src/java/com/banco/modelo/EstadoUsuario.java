package com.banco.modelo;

import com.banco.util.log.ControlLog;
import org.apache.logging.log4j.Logger;

/**
 * Estados posibles de un usuario (columna usuario.estado).
 * Es el mismo enum EstadoCliente del proyecto de escritorio, renombrado
 * porque ahora la tabla se llama usuario.
 *
 * Solo los usuarios ACTIVO pueden iniciar sesion.
 *
 * @author Equipo POO941
 */
public enum EstadoUsuario {
    ACTIVO("Activo"),
    INACTIVO("Inactivo"),
    BLOQUEADO("Bloqueado");

    // texto tal cual esta guardado en la base de datos
    // logger (en un enum va despues de las constantes)
    private static final Logger log = ControlLog.getLog(EstadoUsuario.class);

    private final String etiqueta;

    EstadoUsuario(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /** Convierte el texto de la base de datos ("Activo") en el enum (ACTIVO). */
    public static EstadoUsuario desdeEtiqueta(String texto) {
        for (EstadoUsuario e : values()) {
            if (e.etiqueta.equalsIgnoreCase(texto)) {
                return e;
            }
        }
        log.error("Estado de usuario no valido en la base de datos: " + texto);
        throw new IllegalArgumentException("Estado de usuario no válido: " + texto);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
