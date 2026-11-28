package com.banco.excepcion;

public class MismaCuentaException extends OperacionBancariaException {

    private static final long serialVersionUID = 1L;

    public MismaCuentaException() {
        super("La cuenta origen y la cuenta destino no pueden ser la misma.");
    }
}