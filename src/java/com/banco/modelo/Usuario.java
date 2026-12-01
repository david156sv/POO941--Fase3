package com.banco.modelo;

import java.io.Serializable;

/**
 * JavaBean que representa un usuario del sistema (una fila de la tabla usuario).
 * Antes en el proyecto de escritorio se llamaba Cliente.
 *
 * Reglas de un JavaBean (por eso los JSP lo pueden usar con jsp:useBean):
 *  1) es una clase publica
 *  2) tiene un constructor vacio publico
 *  3) los atributos son private y se leen/escriben con getters y setters
 *  4) implementa Serializable (Tomcat puede guardar la sesion en disco y
 *     el usuario logueado se guarda en la sesion)
 *
 * Campo clave (contraseña):
 *  - Se usa SOLO para el login: el LoginServlet llena correo y clave con lo que
 *    escribio la persona en el formulario y se lo pasa al UsuarioDAO.
 *  - El usuario que devuelve el DAO trae la clave en null (la columna clave de la
 *    BD nunca se lee), asi el bean que se guarda en la sesion no lleva la contraseña.
 *  - La pagina de bienvenida NO muestra la clave.
 *
 * @author Equipo POO941
 */
public class Usuario implements Serializable {

    private Integer permisosPaginas;

    public Integer getPermisosPaginas() {
        return permisosPaginas;
    }

    public void setPermisosPaginas(Integer permisosPaginas) {
        this.permisosPaginas = permisosPaginas;
    }

    public boolean puedeVer(PaginaPortal pagina) {
        return getRol() == pagina.getRol() && (!pagina.isConfigurable() || permisosPaginas == null
                || (permisosPaginas & pagina.getBit()) != 0);
    }

    // numero de version para la serializacion (lo pide Serializable)
    private static final long serialVersionUID = 1L;

    private int idUsuario;            // id_usuario (llave primaria)
    private String codigoUsuario;     // codigo_usuario (ej. CLI-0001, ADM-0001)
    private String dui;               // dui
    private String nombreCompleto;    // nombre_completo
    private String telefono;          // telefono
    private String correo;            // correo (se usa para iniciar sesion)
    private String clave;             // clave (contraseña para iniciar sesion, solo se usa en el login)
    private String direccion;         // direccion
    private EstadoUsuario estado;     // estado (Activo, Inactivo, Bloqueado)
    private Rol rol;                  // rol (viene de la tabla rol con el JOIN)

    // constructor vacio: obligatorio para que sea JavaBean
    public Usuario() {
    }

    // ---------------- getters y setters ----------------

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getCodigoUsuario() {
        return codigoUsuario;
    }

    public void setCodigoUsuario(String codigoUsuario) {
        this.codigoUsuario = codigoUsuario;
    }

    public String getDui() {
        return dui;
    }

    public void setDui(String dui) {
        this.dui = dui;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public EstadoUsuario getEstado() {
        return estado;
    }

    public void setEstado(EstadoUsuario estado) {
        this.estado = estado;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    // metodo de ayuda: true si el usuario puede iniciar sesion
    public boolean isActivo() {
        return estado == EstadoUsuario.ACTIVO;
    }

    @Override
    public String toString() {
        return codigoUsuario + " - " + nombreCompleto + " (" + rol + ")";
    }
}
