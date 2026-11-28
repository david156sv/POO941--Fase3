package com.banco.excepcion;

public class CuentaAjenaException extends OperacionBancariaException {

    private static final long serialVersionUID = 1L;

    public CuentaAjenaException(String numeroCuenta) {
        super("La cuenta " + numeroCuenta + " no pertenece a su usuario. "
            + "Solo puede transferir desde sus propias cuentas.");
    }
}