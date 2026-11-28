package com.banco.modelo;

import com.banco.util.log.ControlLog;
import org.apache.logging.log4j.Logger;

/**
 * Estados de una cuenta (columna cuenta_bancaria.estado).
 * Solo las cuentas que esten ACTIVAS pueden enviar o recibir dinero.
 */
public enum EstadoCuenta {
    ACTIVA("Activa"),
    INACTIVA("Inactiva"),
    BLOQUEADA("Bloqueada");

    private static final Logger log = ControlLog.getLog(EstadoCuenta.class);
    private final String etiqueta;

    EstadoCuenta(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static EstadoCuenta desdeEtiqueta(String texto) {
        for (EstadoCuenta e : values()) {
            if (e.etiqueta.equalsIgnoreCase(texto)) {
                return e;
            }
        }
        log.error("Estado de cuenta no valido en la base de datos: " + texto);
        throw new IllegalArgumentException("Estado de cuenta no válido: " + texto);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}