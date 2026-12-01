package com.banco.dao;

import com.banco.modelo.Cuenta;
import com.banco.modelo.EstadoCuenta;
import com.banco.modelo.TipoCuenta;
import com.banco.util.ConexionDB;
import com.banco.util.log.ControlLog;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.Logger;


public class CuentaDAO {

    private static final Logger log = ControlLog.getLog(CuentaDAO.class);

    private static final String COLUMNAS =
            "id_cuenta, numero_cuenta, id_usuario, tipo_cuenta, saldo, fecha_apertura, estado";

    private static final String SQL_POR_USUARIO =
            "SELECT " + COLUMNAS + " FROM cuenta_bancaria WHERE id_usuario = ? ORDER BY numero_cuenta";

    private static final String SQL_ACTIVAS_POR_USUARIO =
            "SELECT " + COLUMNAS + " FROM cuenta_bancaria "
          + "WHERE id_usuario = ? AND estado = 'Activa' ORDER BY numero_cuenta";


    private static final String SQL_CON_TITULAR =
            "SELECT c.id_cuenta, c.numero_cuenta, c.id_usuario, c.tipo_cuenta, c.saldo, "
          + "       c.fecha_apertura, c.estado, u.nombre_completo "
          + "FROM cuenta_bancaria c INNER JOIN usuario u ON u.id_usuario = c.id_usuario ";
    private static final String SQL_POR_NUMERO = SQL_CON_TITULAR + "WHERE c.numero_cuenta = ?";

    public List<Cuenta> listarTodas(EstadoCuenta estado) throws SQLException {
        String sql = SQL_CON_TITULAR + (estado == null ? "" : "WHERE c.estado = ? ")
                + "ORDER BY c.numero_cuenta";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (estado != null) {
                ps.setString(1, estado.getEtiqueta());
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Cuenta> cuentas = new ArrayList<>();
                while (rs.next()) {
                    cuentas.add(mapearConTitular(rs));
                }
                return cuentas;
            }
        }
    }

    public boolean abrirCuenta(Cuenta cuenta) throws SQLException {
        String sql = "INSERT INTO cuenta_bancaria (numero_cuenta, id_usuario, tipo_cuenta, fecha_apertura) "
                + "SELECT ?, u.id_usuario, ?, CURRENT_DATE FROM usuario u INNER JOIN rol r ON r.id_rol = u.id_rol "
                + "WHERE u.id_usuario = ? AND r.rol = 'Cliente' AND u.estado = 'Activo'";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cuenta.getNumeroCuenta());
            ps.setString(2, cuenta.getTipoCuenta().getEtiqueta());
            ps.setInt(3, cuenta.getIdUsuario());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean actualizarEstado(int idCuenta, EstadoCuenta estado) throws SQLException {
        String sql = "UPDATE cuenta_bancaria SET estado = ? WHERE id_cuenta = ?";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado.getEtiqueta());
            ps.setInt(2, idCuenta);
            return ps.executeUpdate() == 1;
        }
    }


    private static final String SQL_PROPIA =
            "SELECT " + COLUMNAS + " FROM cuenta_bancaria WHERE numero_cuenta = ? AND id_usuario = ?";


    private static final String SQL_BLOQUEO =
            "SELECT " + COLUMNAS + " FROM cuenta_bancaria WHERE numero_cuenta = ? FOR UPDATE";

    private static final String SQL_UPDATE_SALDO =
            "UPDATE cuenta_bancaria SET saldo = ? WHERE id_cuenta = ?";

    public List<Cuenta> listarPorUsuario(int idUsuario) throws SQLException {
        log.debug("Consultando cuentas del usuario " + idUsuario);
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(SQL_POR_USUARIO)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                List<Cuenta> lista = leer(rs);
                log.info("Cuentas encontradas para usuario " + idUsuario + ": " + lista.size());
                return lista;
            }
        } catch (SQLException e) {
            log.error("Error al consultar cuentas del usuario " + idUsuario + ": " + e.getMessage());
            throw e;
        }
    }

    public List<Cuenta> listarActivasPorUsuario(int idUsuario) throws SQLException {
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ACTIVAS_POR_USUARIO)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return leer(rs);
            }
        }
    }

    public Cuenta obtenerPorNumero(String numeroCuenta) throws SQLException {
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(SQL_POR_NUMERO)) {
            ps.setString(1, numeroCuenta);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return mapearConTitular(rs);
            }
        }
    }

    public Cuenta obtenerPropia(int idUsuario, String numeroCuenta) throws SQLException {
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(SQL_PROPIA)) {
            ps.setString(1, numeroCuenta);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
                log.warn("Usuario " + idUsuario + " intento usar la cuenta " + numeroCuenta + " que no es suya");
                return null;
            }
        }
    }

    public Cuenta bloquearPorNumero(Connection con, String numeroCuenta) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_BLOQUEO)) {
            ps.setString(1, numeroCuenta);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public int actualizarSaldo(Connection con, int idCuenta, BigDecimal nuevoSaldo) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_UPDATE_SALDO)) {
            ps.setBigDecimal(1, nuevoSaldo);
            ps.setInt(2, idCuenta);
            return ps.executeUpdate();
        }
    }

    private List<Cuenta> leer(ResultSet rs) throws SQLException {
        List<Cuenta> lista = new ArrayList<>();
        while (rs.next()) {
            lista.add(mapear(rs));
        }
        return lista;
    }

    private Cuenta mapear(ResultSet rs) throws SQLException {
        Cuenta c = new Cuenta();
        c.setIdCuenta(rs.getInt("id_cuenta"));
        c.setNumeroCuenta(rs.getString("numero_cuenta"));
        c.setIdUsuario(rs.getInt("id_usuario"));
        c.setTipoCuenta(TipoCuenta.desdeEtiqueta(rs.getString("tipo_cuenta")));
        c.setSaldo(rs.getBigDecimal("saldo"));
        Date f = rs.getDate("fecha_apertura");
        c.setFechaApertura(f == null ? null : f.toLocalDate());
        c.setEstado(EstadoCuenta.desdeEtiqueta(rs.getString("estado")));
        return c;
    }

    private Cuenta mapearConTitular(ResultSet rs) throws SQLException {
        Cuenta cuenta = mapear(rs);
        cuenta.setNombreTitular(rs.getString("nombre_completo"));
        return cuenta;
    }
}
