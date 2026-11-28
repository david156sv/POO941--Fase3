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
import org.apache.logging.log4j.Logger;

/**
 * DAO (Data Access Object) de la tabla usuario.
 * Aqui va todo el SQL de usuarios; los servlets nunca escriben SQL.
 *
 * Es la version web del ClienteDAO de escritorio, pero solo con lo que necesita
 * la Persona 1 (iniciar sesion).
 *
 * @author Equipo POO941
 */
public class UsuarioDAO {

    private static final Logger log = ControlLog.getLog(UsuarioDAO.class);

    // columnas que leemos: datos del usuario + el nombre del rol (JOIN con la tabla rol)
    // OJO: la columna clave NO se lee en el SELECT, solo se compara en el WHERE
    //      (asi la contraseña de la BD nunca llega al JavaBean que se guarda en la sesion)
    private static final String SQL_LOGIN =
            "SELECT u.id_usuario, u.codigo_usuario, u.dui, u.nombre_completo, u.telefono, "
          + "       u.correo, u.direccion, u.estado, r.rol "
          + "FROM usuario u "
          + "INNER JOIN rol r ON r.id_rol = u.id_rol "      // une el usuario con su rol
          + "WHERE u.correo = ? AND u.clave = ?";           // ? = parametros (evitan SQL injection)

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
        return u;
    }
}
