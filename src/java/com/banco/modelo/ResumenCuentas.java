package com.banco.modelo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * JavaBean con el resumen de las cuentas del cliente logueado.
 * Se calcula a partir de la lista que devuelve CuentaDAO .
 * 
 */
public class ResumenCuentas implements Serializable {

    private static final long serialVersionUID = 1L;

    private int cantidadCuentas;
    private int cuentasActivas;
    private BigDecimal saldoTotal = BigDecimal.ZERO;

    public ResumenCuentas() {
    }

    public ResumenCuentas(List<Cuenta> cuentas) {
        if (cuentas != null) {
            for (Cuenta c : cuentas) {
                cantidadCuentas++;
                if (c.isOperable()) {
                    cuentasActivas++;
                }
                if (c.getSaldo() != null) {
                    saldoTotal = saldoTotal.add(c.getSaldo());
                }
            }
        }
    }

    public int getCantidadCuentas() {
        return cantidadCuentas;
    }

    public void setCantidadCuentas(int cantidadCuentas) {
        this.cantidadCuentas = cantidadCuentas;
    }

    public int getCuentasActivas() {
        return cuentasActivas;
    }

    public void setCuentasActivas(int cuentasActivas) {
        this.cuentasActivas = cuentasActivas;
    }

    public BigDecimal getSaldoTotal() {
        return saldoTotal;
    }

    public void setSaldoTotal(BigDecimal saldoTotal) {
        this.saldoTotal = saldoTotal;
    }

    public String getSaldoTotalTexto() {
        return saldoTotal == null ? "0.00" : saldoTotal.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}