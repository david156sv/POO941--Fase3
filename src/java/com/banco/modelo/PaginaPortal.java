package com.banco.modelo;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum PaginaPortal {
    ADMIN_INICIO(Rol.ADMINISTRADOR, "inicio", "Inicio", 0),
    ADMIN_USUARIOS(Rol.ADMINISTRADOR, "usuarios", "Usuarios", 0),
    ADMIN_CLIENTES(Rol.ADMINISTRADOR, "clientes", "Clientes", 1),
    ADMIN_CUENTAS(Rol.ADMINISTRADOR, "cuentas", "Cuentas", 2),
    ADMIN_REPORTES(Rol.ADMINISTRADOR, "reportes", "Reportes", 4),
    CAJERO_INICIO(Rol.CAJERO, "inicio", "Inicio", 0),
    CAJERO_DEPOSITO(Rol.CAJERO, "deposito", "Depósitos", 8),
    CAJERO_RETIRO(Rol.CAJERO, "retiro", "Retiros", 16),
    CAJERO_TRANSFERENCIA(Rol.CAJERO, "transferencia", "Transferencias", 32),
    CLIENTE_INICIO(Rol.CLIENTE, "inicio", "Inicio", 0),
    CLIENTE_CUENTAS(Rol.CLIENTE, "cuentas", "Mis cuentas", 64),
    CLIENTE_MOVIMIENTOS(Rol.CLIENTE, "movimientos", "Historial", 128),
    CLIENTE_TRANSFERENCIA(Rol.CLIENTE, "transferencia", "Transferencias", 256);

    private final Rol rol;
    private final String ruta;
    private final String etiqueta;
    // Cada bit identifica una página persistida. Cero indica una página obligatoria.
    private final int bit;

    PaginaPortal(Rol rol, String ruta, String etiqueta, int bit) {
        this.rol = rol;
        this.ruta = rol.getCarpeta() + ruta;
        this.etiqueta = etiqueta;
        this.bit = bit;
    }

    public Rol getRol() {
        return rol;
    }

    public String getRuta() {
        return ruta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public int getBit() {
        return bit;
    }

    public boolean isConfigurable() {
        return bit != 0;
    }

    public static List<PaginaPortal> para(Rol rol) {
        return Arrays.stream(values()).filter(pagina -> pagina.rol == rol).collect(Collectors.toList());
    }
}
