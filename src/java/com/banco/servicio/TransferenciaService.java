package com.banco.servicio;

import com.banco.dao.CuentaDAO;
import com.banco.dao.MovimientoDAO;
import com.banco.excepcion.CuentaAjenaException;
import com.banco.excepcion.CuentaNoEncontradaException;
import com.banco.excepcion.EstadoCuentaInvalidoException;
import com.banco.excepcion.FondosInsuficientesException;
import com.banco.excepcion.MismaCuentaException;
import com.banco.excepcion.MontoInvalidoException;
import com.banco.excepcion.OperacionBancariaException;
import com.banco.modelo.Cuenta;
import com.banco.modelo.Movimiento;
import com.banco.modelo.TipoMovimiento;
import com.banco.util.ConexionDB;
import com.banco.util.log.ControlLog;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import org.apache.logging.log4j.Logger;


public class TransferenciaService {

    private static final Logger log = ControlLog.getLog(TransferenciaService.class);

    private final CuentaDAO cuentaDAO = new CuentaDAO();
    private final MovimientoDAO movimientoDAO = new MovimientoDAO();

    /** Limite de la columna DECIMAL(12,2). */
    private static final BigDecimal MONTO_MAXIMO = new BigDecimal("9999999999.99");
    private static final int MAX_DESCRIPCION = 150;   // deja espacio para el prefijo (varchar 200)

    /**
     * Transfiere dinero desde una cuenta PROPIA del cliente hacia cualquier
     * cuenta activa del banco (propia o de un tercero).
     *
     * @param idUsuario     id del usuario de la sesion (nunca viene del formulario)
     * @param numeroOrigen  cuenta que debe pertenecer a ese usuario
     * @param numeroDestino cuenta destino (propia o de tercero)
     * @return el Movimiento de la cuenta origen (trae el saldo resultante)
     */
    public Movimiento transferir(int idUsuario, String numeroOrigen, String numeroDestino,
                                 BigDecimal monto, String descripcion)
            throws OperacionBancariaException, SQLException {

        // 1) validaciones que no necesitan base de datos
        monto = validarMonto(monto);
        String origen = limpiar(numeroOrigen);
        String destino = limpiar(numeroDestino);

        if (origen.isEmpty()) {
            throw new MontoInvalidoException("Debe seleccionar la cuenta origen.");
        }
        if (destino.isEmpty()) {
            throw new CuentaNoEncontradaException("(vacío)");
        }
        if (origen.equals(destino)) {
            throw new MismaCuentaException();
        }
        String detalle = limitarDescripcion(descripcion);

        log.debug("Transferencia solicitada: usuario=" + idUsuario + " " + origen + " -> " + destino
                + " monto=" + monto.toPlainString());

        Connection con = ConexionDB.getConexion();
        try {
            con.setAutoCommit(false);   // 2) inicia la transaccion

            // 3) bloqueo de las dos filas, SIEMPRE en el mismo orden 
            // (ordenar por numero evita interbloqueos si dos clientes transfieren cruzado)
            Cuenta primera;
            Cuenta segunda;
            if (origen.compareTo(destino) < 0) {
                primera = bloquear(con, origen);
                segunda = bloquear(con, destino);
            } else {
                primera = bloquear(con, destino);
                segunda = bloquear(con, origen);
            }
            Cuenta cOrigen = origen.equals(primera.getNumeroCuenta()) ? primera : segunda;
            Cuenta cDestino = origen.equals(primera.getNumeroCuenta()) ? segunda : primera;

            //  4) la cuenta origen debe ser del cliente logueado 
            if (!cOrigen.isPropiaDe(idUsuario)) {
                throw new CuentaAjenaException(origen);
            }

            //  5) ambas cuentas deben estar Activas 
            if (!cOrigen.isOperable()) {
                throw new EstadoCuentaInvalidoException(origen, cOrigen.getEstado());
            }
            if (!cDestino.isOperable()) {
                throw new EstadoCuentaInvalidoException(destino, cDestino.getEstado());
            }

            // 6) saldo suficiente en la origen
            if (cOrigen.getSaldo().compareTo(monto) < 0) {
                throw new FondosInsuficientesException(cOrigen.getSaldo(), monto);
            }

            // 7) calculo de los nuevos saldos (BigDecimal, exacto)
            BigDecimal saldoOrigen = cOrigen.getSaldo().subtract(monto);
            BigDecimal saldoDestino = cDestino.getSaldo().add(monto);

            cuentaDAO.actualizarSaldo(con, cOrigen.getIdCuenta(), saldoOrigen);
            cuentaDAO.actualizarSaldo(con, cDestino.getIdCuenta(), saldoDestino);

            // 8) los DOS movimientos con la convencion del equipo 
            LocalDateTime ahora = LocalDateTime.now();
            String sufijo = detalle.isEmpty() ? "" : " - " + detalle;

            Movimiento salida = new Movimiento(cOrigen.getIdCuenta(), TipoMovimiento.TRANSFERENCIA,
                    monto, Movimiento.PREFIJO_ENVIADA + destino + sufijo, saldoOrigen);
            Movimiento entrada = new Movimiento(cDestino.getIdCuenta(), TipoMovimiento.TRANSFERENCIA,
                    monto, Movimiento.PREFIJO_RECIBIDA + origen + sufijo, saldoDestino);
            salida.setFechaHora(ahora);
            entrada.setFechaHora(ahora);   

            movimientoDAO.insertar(con, salida);
            movimientoDAO.insertar(con, entrada);

            con.commit();          
            log.info("Transferencia OK usuario=" + idUsuario + " " + origen + " -> " + destino
                    + " monto=" + monto.toPlainString()
                    + " saldoOrigen=" + saldoOrigen.toPlainString()
                    + " saldoDestino=" + saldoDestino.toPlainString());
            return salida;

        } catch (OperacionBancariaException e) {
            deshacer(con);
            log.warn("Transferencia rechazada (" + e.getClass().getSimpleName() + "): " + e.getMessage());
            throw e;
        } catch (SQLException e) {
            deshacer(con);
            log.error("Error de base de datos en la transferencia, se revirtio todo", e);
            throw e;
        } finally {
            try {
                con.setAutoCommit(true);
            } catch (SQLException e) {
                log.warn("No se pudo restaurar autoCommit: " + e.getMessage());
            }
            try {
                con.close();
            } catch (SQLException e) {
                log.warn("No se pudo cerrar la conexion: " + e.getMessage());
            }
        }
    }

    // metodos privados de apoyo

    private Cuenta bloquear(Connection con, String numero) throws SQLException, CuentaNoEncontradaException {
        Cuenta c = cuentaDAO.bloquearPorNumero(con, numero);
        if (c == null) {
            throw new CuentaNoEncontradaException(numero);
        }
        return c;
    }

    private void deshacer(Connection con) {
        try {
            con.rollback();
            log.debug("Rollback ejecutado: ningun saldo ni movimiento fue modificado");
        } catch (SQLException e) {
            log.error("Fallo el rollback", e);
        }
    }

    /** Valida el monto y lo deja con 2 decimales. */
    private BigDecimal validarMonto(BigDecimal monto) throws MontoInvalidoException {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new MontoInvalidoException(monto);
        }
        if (monto.stripTrailingZeros().scale() > 2) {
            throw new MontoInvalidoException("El monto solo admite 2 decimales (centavos).");
        }
        if (monto.compareTo(MONTO_MAXIMO) > 0) {
            throw new MontoInvalidoException("El monto excede el máximo permitido por el sistema.");
        }
        return monto.setScale(2, RoundingMode.HALF_UP);
    }

    private static String limpiar(String texto) {
        return texto == null ? "" : texto.trim();
    }

    private static String limitarDescripcion(String descripcion) {
        String d = limpiar(descripcion);
        return d.length() > MAX_DESCRIPCION ? d.substring(0, MAX_DESCRIPCION) : d;
    }
}