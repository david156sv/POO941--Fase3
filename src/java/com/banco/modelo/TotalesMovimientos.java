package com.banco.modelo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * JavaBean con los totales de movimientos del banco (reportes del Administrador).
 * Serializable y con constructor vacio, igual que los demas beans del proyecto.
 * Los campos arrancan en ZERO para que el JSP nunca reciba null.
 */
public class TotalesMovimientos implements Serializable {

    private static final long serialVersionUID = 1L;

    private BigDecimal depositado = BigDecimal.ZERO;
    private BigDecimal retirado = BigDecimal.ZERO;
    private BigDecimal transferido = BigDecimal.ZERO;

    public TotalesMovimientos() {
    }

    public BigDecimal getDepositado() { return depositado; }
    public void setDepositado(BigDecimal v) { this.depositado = v == null ? BigDecimal.ZERO : v; }

    public BigDecimal getRetirado() { return retirado; }
    public void setRetirado(BigDecimal v) { this.retirado = v == null ? BigDecimal.ZERO : v; }

    public BigDecimal getTransferido() { return transferido; }
    public void setTransferido(BigDecimal v) { this.transferido = v == null ? BigDecimal.ZERO : v; }

    public String getDepositadoTexto()  { return depositado.setScale(2, RoundingMode.HALF_UP).toPlainString(); }
    public String getRetiradoTexto()    { return retirado.setScale(2, RoundingMode.HALF_UP).toPlainString(); }
    public String getTransferidoTexto() { return transferido.setScale(2, RoundingMode.HALF_UP).toPlainString(); }
}