package com.banco.excepcion;

import com.banco.modelo.EstadoCuenta;

/** La cuenta no esta Activa: no puede enviar ni recibir dinero. */
public class EstadoCuentaInvalidoException extends OperacionBancariaException {

    private static final long serialVersionUID = 1L;

    public EstadoCuentaInvalidoException(String numeroCuenta, EstadoCuenta estado) {
        super("La cuenta " + numeroCuenta + " se encuentra " + estado
            + ". Solo las cuentas Activas pueden realizar operaciones.");
    }
}