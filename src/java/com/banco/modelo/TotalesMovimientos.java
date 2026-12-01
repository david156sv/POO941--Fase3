package com.banco.modelo;

import java.math.BigDecimal;

public class TotalesMovimientos {

    private BigDecimal depositado;
    private BigDecimal retirado;
    private BigDecimal transferido;

    public BigDecimal getDepositado() {
        return depositado;
    }

    public void setDepositado(BigDecimal depositado) {
        this.depositado = depositado;
    }

    public BigDecimal getRetirado() {
        return retirado;
    }

    public void setRetirado(BigDecimal retirado) {
        this.retirado = retirado;
    }

    public BigDecimal getTransferido() {
        return transferido;
    }

    public void setTransferido(BigDecimal transferido) {
        this.transferido = transferido;
    }
}
