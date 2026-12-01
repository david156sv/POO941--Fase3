package com.banco.dao;

import com.banco.modelo.EstadoUsuario;
import com.banco.modelo.Rol;
import com.banco.modelo.Usuario;
import com.banco.util.ConexionDB;
import com.banco.util.Seguridad;
import com.banco.util.log.ControlLog;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.Logger;

/**
 * DAO (Data Access Object) de la tabla usuario.
 * Aqui va todo el SQL de usuarios; los servlets nunca escriben SQL.
 *
 * Reutiliza el modelo de clientes del sistema de escritorio.
 *
 * @author Equipo POO941
 */
public class UsuarioDAO {

    private static final Logger log = ControlLog.getLog(UsuarioDAO.class);

    // columnas que leemos: datos del usuario + el nombre del rol (JOIN con la tabla rol)
    // OJO: la columna clave NO se lee en el SELECT, solo se compara en el WHERE
    //      (asi la contraseña de la BD nunca llega al JavaBean que se guarda en la sesion)
    private static final String SQL_USUARIOS =
            "SELECT u.id_usuario, u.codigo_usuario, u.dui, u.nombre_completo, u.telefono, "
          + "       u.correo, u.direccion, u.estado, u.permisos_paginas, r.rol "
          + "FROM usuario u "
          + "INNER JOIN rol r ON r.id_rol = u.id_rol ";
    private static final String SQL_LOGIN = SQL_USUARIOS + "WHERE u.correo = ? AND u.clave = ?";

    public List<Usuario> listarClientes() throws SQLException {
        return listar("WHERE r.rol = 'Cliente' ");
    }

    public List<Usuario> listarUsuarios() throws SQLException {
        return listar("");
    }

    private List<Usuario> listar(String filtro) throws SQLException {
        String sql = SQL_USUARIOS + filtro + "ORDER BY u.nombre_completo, u.id_usuario";
        List<Usuario> usuarios = new ArrayList<>();
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                usuarios.add(mapear(rs));
            }
        }
        return usuarios;
    }

    public Usuario obtenerPorId(int idUsuario) throws SQLException {
        String sql = SQL_USUARIOS + "WHERE u.id_usuario = ?";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public boolean guardarPermisos(int idUsuario, Rol rol, Integer permisos) throws SQLException {
        String sql = "UPDATE usuario u INNER JOIN rol r ON r.id_rol = u.id_rol "
                + "SET u.permisos_paginas = ? WHERE u.id_usuario = ? AND r.rol = ?";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, permisos, java.sql.Types.INTEGER);
            ps.setInt(2, idUsuario);
            ps.setString(3, rol.getEtiqueta());
            return ps.executeUpdate() == 1;
        }
    }

    public int registrarUsuario(Usuario usuario) throws SQLException {
        return registrarUsuario(usuario, usuario.getRol());
    }

    private int registrarUsuario(Usuario usuario, Rol rol) throws SQLException {
        String sql = "INSERT INTO usuario (codigo_usuario, dui, nombre_completo, telefono, correo, direccion, estado, clave, id_rol) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, (SELECT id_rol FROM rol WHERE rol = ?))";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            cargarDatosUsuario(ps, usuario);
            ps.setString(8, Seguridad.cifrarClave(usuario.getClave()));
            ps.setString(9, rol.getEtiqueta());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    return claves.getInt(1);
                }
            }
            throw new SQLException("No se obtuvo el identificador del usuario registrado.");
        }
    }

    public boolean guardarCliente(Usuario cliente) throws SQLException {
        if (cliente.getIdUsuario() == 0) {
            return registrarUsuario(cliente, Rol.CLIENTE) > 0;
        }
        String sql = "UPDATE usuario u INNER JOIN rol r ON r.id_rol = u.id_rol "
                + "SET u.codigo_usuario = ?, u.dui = ?, u.nombre_completo = ?, u.telefono = ?, "
                + "u.correo = ?, u.direccion = ?, u.estado = ? WHERE u.id_usuario = ? AND r.rol = 'Cliente'";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            cargarDatosUsuario(ps, cliente);
            ps.setInt(8, cliente.getIdUsuario());
            return ps.executeUpdate() == 1;
        }
    }

    private void cargarDatosUsuario(PreparedStatement ps, Usuario usuario) throws SQLException {
        ps.setString(1, usuario.getCodigoUsuario());
        ps.setString(2, usuario.getDui());
        ps.setString(3, usuario.getNombreCompleto());
        ps.setString(4, usuario.getTelefono());
        ps.setString(5, usuario.getCorreo());
        ps.setString(6, usuario.getDireccion());
        ps.setString(7, usuario.getEstado().getEtiqueta());
    }

    /**
     * Busca un usuario con ese correo y esa clave.
     *
     * @param datosLogin JavaBean Usuario con el correo y la clave que escribio
     *                   la persona en el formulario de login (la clave en texto normal)
     * @return el Usuario completo si los datos son correctos, o null si no coinciden
     */
    public Usuario autenticar(Usuario datosLogin) throws SQLException {
        log.debug("Buscando usuario con el correo: " + datosLogin.getCorreo());
        // ciframos la clave escrita con SHA-256 para compararla con la guardada en la BD
        // (en la columna usuario.clave esta cifrada, nunca en texto normal)
        String claveCifrada = Seguridad.cifrarClave(datosLogin.getClave());

        // try-with-resources: la conexion, el PreparedStatement y el ResultSet se cierran solos
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LOGIN)) {

            ps.setString(1, datosLogin.getCorreo());   // primer ?  -> correo
            ps.setString(2, claveCifrada);             // segundo ? -> clave cifrada

            log.debug("Ejecutando consulta: " + SQL_LOGIN);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // encontro una fila: el correo y la clave son correctos
                    Usuario u = mapear(rs);
                    log.info("Usuario encontrado: " + u.getCodigoUsuario() + " (" + u.getRol() + ")");
                    return u;
                }
                // no encontro nada: correo o clave incorrectos
                log.debug("No hay usuario con ese correo y esa clave");
                return null;
            }
        } catch (SQLException e) {
            // solo el mensaje: el detalle completo del error lo registra el LoginServlet
            log.error("Error al consultar la tabla usuario: " + e.getMessage());
            throw e;   // la volvemos a lanzar para que el LoginServlet muestre el mensaje
        }
    }

    /** Convierte la fila actual del ResultSet en un objeto Usuario (JavaBean). */
    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setIdUsuario(rs.getInt("id_usuario"));
        u.setCodigoUsuario(rs.getString("codigo_usuario"));
        u.setDui(rs.getString("dui"));
        u.setNombreCompleto(rs.getString("nombre_completo"));
        u.setTelefono(rs.getString("telefono"));
        u.setCorreo(rs.getString("correo"));
        u.setDireccion(rs.getString("direccion"));
        // la clave NO se llena: se queda en null a proposito (no se guarda en la sesion)
        // los textos de la BD se convierten en los enums
        u.setEstado(EstadoUsuario.desdeEtiqueta(rs.getString("estado")));
        u.setRol(Rol.desdeEtiqueta(rs.getString("rol")));
        u.setPermisosPaginas(rs.getObject("permisos_paginas", Integer.class));
        return u;
    }
}
