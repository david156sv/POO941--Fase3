package com.banco.modelo;

import com.banco.util.log.ControlLog;
import org.apache.logging.log4j.Logger;

/**
 * Tipos de movimiento (columna movimiento.tipo_movimiento).
 * Las etiquetas llevan tilde igual que el ENUM de la base de datos que se creo anteriormente.
 */
public enum TipoMovimiento {
    DEPOSITO("Depósito"),
    RETIRO("Retiro"),
    TRANSFERENCIA("Transferencia");

    private static final Logger log = ControlLog.getLog(TipoMovimiento.class);
    private final String etiqueta;

    TipoMovimiento(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static TipoMovimiento desdeEtiqueta(String texto) {
        for (TipoMovimiento t : values()) {
            if (t.etiqueta.equalsIgnoreCase(texto)) {
                return t;
            }
        }
        log.error("Tipo de movimiento no valido en la base de datos: " + texto);
        throw new IllegalArgumentException("Tipo de movimiento no válido: " + texto);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}