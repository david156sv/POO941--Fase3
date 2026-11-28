package com.banco.modelo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * JavaBean de un movimiento (una fila de la tabla movimiento).
 */
public class Movimiento implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm a");

    /** Prefijos exactos que escribe el sistema en la descripcion. */
    public static final String PREFIJO_ENVIADA = "Transferencia enviada a ";
    public static final String PREFIJO_RECIBIDA = "Transferencia recibida de ";

    private static final Pattern PATRON_NUMERO = Pattern.compile("\\d{10,20}");

    private int idMovimiento;
    private int idCuenta;
    private String numeroCuenta;        // viene del JOIN con cuenta_bancaria
    private TipoMovimiento tipoMovimiento;
    private BigDecimal monto;
    private LocalDateTime fechaHora;
    private String descripcion;
    private BigDecimal saldoResultante;

    public Movimiento() {
    }

    /** Constructor que usa el servicio al registrar una operacion. */
    public Movimiento(int idCuenta, TipoMovimiento tipoMovimiento, BigDecimal monto,
                      String descripcion, BigDecimal saldoResultante) {
        this.idCuenta = idCuenta;
        this.tipoMovimiento = tipoMovimiento;
        this.monto = monto;
        this.descripcion = descripcion == null ? "" : descripcion.trim();
        this.saldoResultante = saldoResultante;
        this.fechaHora = LocalDateTime.now();
    }

    public int getIdMovimiento() {
        return idMovimiento;
    }

    public void setIdMovimiento(int idMovimiento) {
        this.idMovimiento = idMovimiento;
    }

    public int getIdCuenta() {
        return idCuenta;
    }

    public void setIdCuenta(int idCuenta) {
        this.idCuenta = idCuenta;
    }

    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public void setNumeroCuenta(String numeroCuenta) {
        this.numeroCuenta = numeroCuenta;
    }

    public TipoMovimiento getTipoMovimiento() {
        return tipoMovimiento;
    }

    public void setTipoMovimiento(TipoMovimiento tipoMovimiento) {
        this.tipoMovimiento = tipoMovimiento;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getSaldoResultante() {
        return saldoResultante;
    }

    public void setSaldoResultante(BigDecimal saldoResultante) {
        this.saldoResultante = saldoResultante;
    }

    // Los helper del sentido dle dinero

    /** true si el dinero SALIO de esta cuenta el retiro o transferencia enviada. */
    public boolean isSalida() {
        if (tipoMovimiento == TipoMovimiento.RETIRO) {
            return true;
        }
        return tipoMovimiento == TipoMovimiento.TRANSFERENCIA && empiezaCon(PREFIJO_ENVIADA);
    }

    /** true si el dinero ENTRO a esta cuenta deposito o transferencia recibida. */
    public boolean isEntrada() {
        if (tipoMovimiento == TipoMovimiento.DEPOSITO) {
            return true;
        }
        return tipoMovimiento == TipoMovimiento.TRANSFERENCIA && empiezaCon(PREFIJO_RECIBIDA);
    }

    /** Signo para el historial */
    public String getSigno() {
        if (isSalida()) {
            return "-";
        }
        if (isEntrada()) {
            return "+";
        }
        return "";
    }

    /** Monto con signo y 2 decimales */
    public String getMontoConSigno() {
        return getSigno() + dinero(monto);
    }

    public String getMontoTexto() {
        return dinero(monto);
    }

    public String getSaldoResultanteTexto() {
        return dinero(saldoResultante);
    }

    public String getFechaHoraTexto() {
        return fechaHora == null ? "" : fechaHora.format(FORMATO);
    }

    /** Clase CSS: verde si entro, rojo si salio. */
    public String getClaseMonto() {
        if (isSalida()) {
            return "monto-salida";
        }
        if (isEntrada()) {
            return "monto-entrada";
        }
        return "monto-neutro";
    }

    /** Numero de la otra cuenta involucrada (solo transferencias). */
    public String getCuentaContraparte() {
        if (tipoMovimiento != TipoMovimiento.TRANSFERENCIA || descripcion == null) {
            return "";
        }
        Matcher m = PATRON_NUMERO.matcher(descripcion);
        return m.find() ? m.group() : "";
    }

    private boolean empiezaCon(String prefijo) {
        return descripcion != null && descripcion.trim().startsWith(prefijo);
    }

    private static String dinero(BigDecimal valor) {
        return valor == null ? "0.00" : valor.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    @Override
    public String toString() {
        return getFechaHoraTexto() + " " + tipoMovimiento + " " + getMontoConSigno();
    }
}