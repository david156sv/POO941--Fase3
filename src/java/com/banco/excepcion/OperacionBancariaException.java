package com.banco.excepcion;

public class OperacionBancariaException extends Exception {

    private static final long serialVersionUID = 1L;

    public OperacionBancariaException(String mensaje) {
        super(mensaje);
    }
}