package com.banco.modelo;

import com.banco.util.log.ControlLog;
import org.apache.logging.log4j.Logger;

/**
 * Tipos de cuenta (columna cuenta_bancaria.tipo_cuenta).
 * 
 */
public enum TipoCuenta {
    AHORRO("Ahorro"),
    CORRIENTE("Corriente");

    private static final Logger log = ControlLog.getLog(TipoCuenta.class);
    private final String etiqueta;

    TipoCuenta(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static TipoCuenta desdeEtiqueta(String texto) {
        for (TipoCuenta t : values()) {
            if (t.etiqueta.equalsIgnoreCase(texto)) {
                return t;
            }
        }
        log.error("Tipo de cuenta no valido en la base de datos: " + texto);
        throw new IllegalArgumentException("Tipo de cuenta no válido: " + texto);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}