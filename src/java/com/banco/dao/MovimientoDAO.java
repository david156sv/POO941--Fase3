package com.banco.dao;

import com.banco.modelo.Movimiento;
import com.banco.modelo.TotalesMovimientos;
import com.banco.modelo.TipoMovimiento;
import com.banco.util.ConexionDB;
import com.banco.util.log.ControlLog;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.Logger;


public class MovimientoDAO {

    private static final Logger log = ControlLog.getLog(MovimientoDAO.class);

    private static final String SQL_INSERT =
            "INSERT INTO movimiento (id_cuenta, tipo_movimiento, monto, fecha_hora, descripcion, saldo_resultante) "
          + "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String COLUMNAS =
            "m.id_movimiento, m.id_cuenta, c.numero_cuenta, m.tipo_movimiento, m.monto, "
          + "m.fecha_hora, m.descripcion, m.saldo_resultante";

    private static final String DESDE =
            " FROM movimiento m INNER JOIN cuenta_bancaria c ON c.id_cuenta = m.id_cuenta ";

    // el mas reciente primero; id_movimiento desempata cuando la hora es igual
    private static final String ORDEN = " ORDER BY m.fecha_hora DESC, m.id_movimiento DESC";

    private static final String SQL_POR_CUENTA =
            "SELECT " + COLUMNAS + DESDE + "WHERE m.id_cuenta = ?" + ORDEN;

    private static final String SQL_POR_USUARIO =
            "SELECT " + COLUMNAS + DESDE + "WHERE c.id_usuario = ?" + ORDEN;

    private static final String SQL_ULTIMOS =
            "SELECT " + COLUMNAS + DESDE + "WHERE c.id_usuario = ?" + ORDEN + " LIMIT ?";

    public List<Movimiento> listarGenerales() throws SQLException {
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement("SELECT " + COLUMNAS + DESDE + ORDEN);
             ResultSet rs = ps.executeQuery()) {
            return leer(rs);
        }
    }

    public TotalesMovimientos consultarTotales() throws SQLException {
        String sql = "SELECT "
                + "COALESCE(SUM(CASE WHEN tipo_movimiento = ? THEN monto END), 0.00) AS depositado, "
                + "COALESCE(SUM(CASE WHEN tipo_movimiento = ? THEN monto END), 0.00) AS retirado, "
                + "COALESCE(SUM(CASE WHEN tipo_movimiento = ? AND LTRIM(descripcion) LIKE ? THEN monto END), 0.00) AS transferido "
                + "FROM movimiento";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, TipoMovimiento.DEPOSITO.getEtiqueta());
            ps.setString(2, TipoMovimiento.RETIRO.getEtiqueta());
            ps.setString(3, TipoMovimiento.TRANSFERENCIA.getEtiqueta());
            // Una transferencia registra una salida y una entrada. Solo se suma la salida.
            ps.setString(4, Movimiento.PREFIJO_ENVIADA + "%");
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                TotalesMovimientos totales = new TotalesMovimientos();
                totales.setDepositado(rs.getBigDecimal("depositado"));
                totales.setRetirado(rs.getBigDecimal("retirado"));
                totales.setTransferido(rs.getBigDecimal("transferido"));
                return totales;
            }
        }
    }

    public int insertar(Connection con, Movimiento m) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            int i = 1;
            ps.setInt(i++, m.getIdCuenta());
            ps.setString(i++, m.getTipoMovimiento().getEtiqueta());
            ps.setBigDecimal(i++, m.getMonto());
            ps.setTimestamp(i++, Timestamp.valueOf(m.getFechaHora()));
            ps.setString(i++, m.getDescripcion());
            ps.setBigDecimal(i, m.getSaldoResultante());
            int filas = ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    m.setIdMovimiento(claves.getInt(1));
                }
            }
            log.debug("Movimiento insertado id=" + m.getIdMovimiento() + " cuenta=" + m.getIdCuenta());
            return filas;
        }
    }

    public List<Movimiento> listarPorCuenta(int idCuenta) throws SQLException {
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(SQL_POR_CUENTA)) {
            ps.setInt(1, idCuenta);
            try (ResultSet rs = ps.executeQuery()) {
                return leer(rs);
            }
        }
    }

    public List<Movimiento> listarPorUsuario(int idUsuario) throws SQLException {
        log.debug("Consultando historial del usuario " + idUsuario);
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(SQL_POR_USUARIO)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                List<Movimiento> lista = leer(rs);
                log.info("Movimientos del usuario " + idUsuario + ": " + lista.size());
                return lista;
            }
        } catch (SQLException e) {
            log.error("Error al consultar historial del usuario " + idUsuario + ": " + e.getMessage());
            throw e;
        }
    }

    public List<Movimiento> listarUltimosPorUsuario(int idUsuario, int limite) throws SQLException {
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ULTIMOS)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, limite);
            try (ResultSet rs = ps.executeQuery()) {
                return leer(rs);
            }
        }
    }

    private List<Movimiento> leer(ResultSet rs) throws SQLException {
        List<Movimiento> lista = new ArrayList<>();
        while (rs.next()) {
            lista.add(mapear(rs));
        }
        return lista;
    }

    private Movimiento mapear(ResultSet rs) throws SQLException {
        Movimiento m = new Movimiento();
        m.setIdMovimiento(rs.getInt("id_movimiento"));
        m.setIdCuenta(rs.getInt("id_cuenta"));
        m.setNumeroCuenta(rs.getString("numero_cuenta"));
        m.setTipoMovimiento(TipoMovimiento.desdeEtiqueta(rs.getString("tipo_movimiento")));
        m.setMonto(rs.getBigDecimal("monto"));
        Timestamp ts = rs.getTimestamp("fecha_hora");
        m.setFechaHora(ts == null ? null : ts.toLocalDateTime());
        m.setDescripcion(rs.getString("descripcion"));
        m.setSaldoResultante(rs.getBigDecimal("saldo_resultante"));
        return m;
    }
}
