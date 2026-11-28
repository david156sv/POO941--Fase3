package com.banco.modelo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * JavaBean de una cuenta bancaria (una fila de cuenta_bancaria).
 * Es el Cuenta del escritorio adaptado a la web:
 *   - idCliente  -> idUsuario (la tabla cliente ahora se llama usuario)
 *   - implements Serializable (puede viajar en sesion/request)
 *
 * Los getters "Texto" existen para que los JSP muestren valores ya formateados
 * sin escribir logica de presentacion en la vista.
 */
public class Cuenta implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private int idCuenta;
    private String numeroCuenta;
    private int idUsuario;              // Usuario de nuestra cuenta
    private TipoCuenta tipoCuenta;
    private BigDecimal saldo;
    private LocalDate fechaApertura;
    private EstadoCuenta estado;
    private String nombreTitular;       // solo presenta y viene del JOIN con usuario

    
    public Cuenta() {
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
        this.numeroCuenta = numeroCuenta == null ? "" : numeroCuenta.trim();
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public TipoCuenta getTipoCuenta() {
        return tipoCuenta;
    }

    public void setTipoCuenta(TipoCuenta tipoCuenta) {
        this.tipoCuenta = tipoCuenta;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public void setSaldo(BigDecimal saldo) {
        this.saldo = saldo;
    }

    public LocalDate getFechaApertura() {
        return fechaApertura;
    }

    public void setFechaApertura(LocalDate fechaApertura) {
        this.fechaApertura = fechaApertura;
    }

    public EstadoCuenta getEstado() {
        return estado;
    }

    public void setEstado(EstadoCuenta estado) {
        this.estado = estado;
    }

    public String getNombreTitular() {
        return nombreTitular;
    }

    public void setNombreTitular(String nombreTitular) {
        this.nombreTitular = nombreTitular;
    }

    // los metodos de ayuda

    /** true si la cuenta puede enviar o recibir dinero. */
    public boolean isOperable() {
        return estado == EstadoCuenta.ACTIVA;
    }

    /** true si esta cuenta pertenece al usuario indicado. */
    public boolean isPropiaDe(int idUsuario) {
        return this.idUsuario == idUsuario;
    }

    /** Saldo con 2 decimales. */
    public String getSaldoTexto() {
        return saldo == null ? "0.00" : saldo.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    public String getFechaAperturaTexto() {
        return fechaApertura == null ? "" : fechaApertura.format(FORMATO_FECHA);
    }

    /** Clase CSS para pintar el estado de verde, gris o rojo. */
    public String getClaseEstado() {
        if (estado == EstadoCuenta.ACTIVA) {
            return "estado-activa";
        }
        if (estado == EstadoCuenta.BLOQUEADA) {
            return "estado-bloqueada";
        }
        return "estado-inactiva";
    }


    
    public String getEtiquetaCombo() {
        return numeroCuenta + " - " + tipoCuenta + " ($" + getSaldoTexto() + ")";
    }

    @Override
    public String toString() {
        return numeroCuenta + " (" + tipoCuenta + ")";
    }
}