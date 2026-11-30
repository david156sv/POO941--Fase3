package com.banco.servicio;

import com.banco.dao.CuentaDAO;
import com.banco.dao.MovimientoDAO;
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

/**
 * Reglas de negocio de las operaciones de VENTANILLA (rol Cajero):
 * depositos, retiros y transferencias entre cualesquiera dos cuentas.
 *
 * Diferencia con TransferenciaService (el del Cliente): aqui NO se exige que la
 * cuenta origen sea del usuario de la sesion, porque el cajero atiende a clientes
 * en ventanilla. Por eso el control de acceso es el rol Cajero (RolFiltro).
 *
 * Cada operacion es una TRANSACCION de base de datos "todo o nada":
 *   1) setAutoCommit(false)           -> inicia la transaccion
 *   2) SELECT ... FOR UPDATE          -> bloquea la fila de la cuenta
 *   3) validaciones (activa, saldo)   -> si falla se lanza una excepcion
 *   4) UPDATE saldo + INSERT movimiento
 *   5) commit()                       -> o rollback() si algo fallo
 *
 * Reutiliza CuentaDAO, MovimientoDAO y las excepciones que ya hizo el equipo.
 */
public class CajaService {

    private static final Logger log = ControlLog.getLog(CajaService.class);

    private final CuentaDAO cuentaDAO = new CuentaDAO();
    private final MovimientoDAO movimientoDAO = new MovimientoDAO();

    /** Limite de la columna DECIMAL(12,2). */
    private static final BigDecimal MONTO_MAXIMO = new BigDecimal("9999999999.99");
    private static final int MAX_DESCRIPCION = 100;

    /** Un bloque de trabajo que se ejecuta dentro de una transaccion. */
    @FunctionalInterface
    private interface Operacion<T> {
        T ejecutar(Connection con) throws OperacionBancariaException, SQLException;
    }

    // ===================== OPERACIONES PUBLICAS =====================

    /** Deposito en ventanilla: suma el monto al saldo de una cuenta Activa. */
    public Movimiento depositar(String codigoCajero, String numeroCuenta,
                                BigDecimal monto, String descripcion)
            throws OperacionBancariaException, SQLException {

        final BigDecimal valor = validarMonto(monto);
        final String numero = validarNumero(numeroCuenta);
        final String sufijo = sufijo(descripcion);
        log.debug("Deposito solicitado por " + codigoCajero + " cuenta=" + numero + " monto=" + valor);

        Movimiento mov = enTransaccion(con -> {
            Cuenta cuenta = bloquear(con, numero);
            exigirActiva(cuenta);

            BigDecimal nuevoSaldo = cuenta.getSaldo().add(valor);
            if (nuevoSaldo.compareTo(MONTO_MAXIMO) > 0) {
                throw new MontoInvalidoException("El depósito excede el saldo máximo permitido para una cuenta.");
            }
            cuentaDAO.actualizarSaldo(con, cuenta.getIdCuenta(), nuevoSaldo);

            Movimiento m = new Movimiento(cuenta.getIdCuenta(), TipoMovimiento.DEPOSITO, valor,
                    "Depósito en ventanilla (" + codigoCajero + ")" + sufijo, nuevoSaldo);
            movimientoDAO.insertar(con, m);
            return m;
        });

        log.info("Deposito OK cajero=" + codigoCajero + " cuenta=" + numero
                + " monto=" + valor.toPlainString() + " saldo=" + mov.getSaldoResultante().toPlainString());
        return mov;
    }

    /** Retiro en ventanilla: resta el monto si la cuenta esta Activa y tiene saldo suficiente. */
    public Movimiento retirar(String codigoCajero, String numeroCuenta,
                              BigDecimal monto, String descripcion)
            throws OperacionBancariaException, SQLException {

        final BigDecimal valor = validarMonto(monto);
        final String numero = validarNumero(numeroCuenta);
        final String sufijo = sufijo(descripcion);
        log.debug("Retiro solicitado por " + codigoCajero + " cuenta=" + numero + " monto=" + valor);

        Movimiento mov = enTransaccion(con -> {
            Cuenta cuenta = bloquear(con, numero);
            exigirActiva(cuenta);

            if (cuenta.getSaldo().compareTo(valor) < 0) {
                throw new FondosInsuficientesException(cuenta.getSaldo(), valor);
            }
            BigDecimal nuevoSaldo = cuenta.getSaldo().subtract(valor);
            cuentaDAO.actualizarSaldo(con, cuenta.getIdCuenta(), nuevoSaldo);

            Movimiento m = new Movimiento(cuenta.getIdCuenta(), TipoMovimiento.RETIRO, valor,
                    "Retiro en ventanilla (" + codigoCajero + ")" + sufijo, nuevoSaldo);
            movimientoDAO.insertar(con, m);
            return m;
        });

        log.info("Retiro OK cajero=" + codigoCajero + " cuenta=" + numero
                + " monto=" + valor.toPlainString() + " saldo=" + mov.getSaldoResultante().toPlainString());
        return mov;
    }

    /**
     * Transferencia asistida en ventanilla entre dos cuentas Activas.
     * Genera DOS movimientos con los mismos prefijos que usa el portal del cliente
     * (Movimiento.PREFIJO_ENVIADA / PREFIJO_RECIBIDA), asi el historial del cliente
     * los muestra bien con su signo y color.
     *
     * @return el movimiento de la cuenta origen (trae el saldo resultante)
     */
    public Movimiento transferir(String codigoCajero, String numeroOrigen, String numeroDestino,
                                 BigDecimal monto, String descripcion)
            throws OperacionBancariaException, SQLException {

        final BigDecimal valor = validarMonto(monto);
        final String origen = validarNumero(numeroOrigen);
        final String destino = validarNumero(numeroDestino);
        if (origen.equals(destino)) {
            throw new MismaCuentaException();
        }
        final String sufijo = sufijo(descripcion);
        final String ventanilla = " - Ventanilla (" + codigoCajero + ")";
        log.debug("Transferencia solicitada por " + codigoCajero + " " + origen + " -> " + destino
                + " monto=" + valor);

        Movimiento salida = enTransaccion(con -> {
            // se bloquean SIEMPRE en el mismo orden (por numero) para evitar interbloqueos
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

            exigirActiva(cOrigen);
            exigirActiva(cDestino);

            if (cOrigen.getSaldo().compareTo(valor) < 0) {
                throw new FondosInsuficientesException(cOrigen.getSaldo(), valor);
            }
            BigDecimal saldoOrigen = cOrigen.getSaldo().subtract(valor);
            BigDecimal saldoDestino = cDestino.getSaldo().add(valor);
            if (saldoDestino.compareTo(MONTO_MAXIMO) > 0) {
                throw new MontoInvalidoException("La transferencia excede el saldo máximo permitido para la cuenta destino.");
            }

            cuentaDAO.actualizarSaldo(con, cOrigen.getIdCuenta(), saldoOrigen);
            cuentaDAO.actualizarSaldo(con, cDestino.getIdCuenta(), saldoDestino);

            LocalDateTime ahora = LocalDateTime.now();
            Movimiento sale = new Movimiento(cOrigen.getIdCuenta(), TipoMovimiento.TRANSFERENCIA, valor,
                    Movimiento.PREFIJO_ENVIADA + destino + ventanilla + sufijo, saldoOrigen);
            Movimiento entra = new Movimiento(cDestino.getIdCuenta(), TipoMovimiento.TRANSFERENCIA, valor,
                    Movimiento.PREFIJO_RECIBIDA + origen + ventanilla + sufijo, saldoDestino);
            sale.setFechaHora(ahora);
            entra.setFechaHora(ahora);

            movimientoDAO.insertar(con, sale);
            movimientoDAO.insertar(con, entra);
            return sale;
        });

        log.info("Transferencia de ventanilla OK cajero=" + codigoCajero + " " + origen + " -> " + destino
                + " monto=" + valor.toPlainString());
        return salida;
    }

    // ===================== UTILES PARA LOS SERVLETS =====================

    /** Convierte el texto del formulario a BigDecimal (acepta coma o punto decimal). */
    public static BigDecimal parsearMonto(String texto) throws MontoInvalidoException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new MontoInvalidoException("Debe ingresar el monto.");
        }
        try {
            return new BigDecimal(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new MontoInvalidoException("El monto debe ser un número decimal, por ejemplo: 250.00");
        }
    }

    /** Nombre del titular para los mensajes de confirmacion ("" si no se puede obtener). */
    public String titularDe(String numeroCuenta) {
        try {
            Cuenta c = cuentaDAO.obtenerPorNumero(numeroCuenta);
            return (c == null || c.getNombreTitular() == null) ? "" : c.getNombreTitular();
        } catch (SQLException e) {
            log.warn("No se pudo obtener el titular de " + numeroCuenta + ": " + e.getMessage());
            return "";
        }
    }

    // ===================== METODOS PRIVADOS =====================

    /** Abre la conexion, ejecuta el trabajo y hace commit; si falla, rollback. */
    private <T> T enTransaccion(Operacion<T> trabajo) throws OperacionBancariaException, SQLException {
        Connection con = ConexionDB.getConexion();
        try {
            con.setAutoCommit(false);
            T resultado = trabajo.ejecutar(con);
            con.commit();
            return resultado;
        } catch (OperacionBancariaException e) {
            deshacer(con);
            log.warn("Operacion rechazada (" + e.getClass().getSimpleName() + "): " + e.getMessage());
            throw e;
        } catch (SQLException e) {
            deshacer(con);
            log.error("Error de base de datos, se revirtio todo", e);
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

    private Cuenta bloquear(Connection con, String numero) throws SQLException, CuentaNoEncontradaException {
        Cuenta c = cuentaDAO.bloquearPorNumero(con, numero);
        if (c == null) {
            throw new CuentaNoEncontradaException(numero);
        }
        return c;
    }

    private void exigirActiva(Cuenta c) throws EstadoCuentaInvalidoException {
        if (!c.isOperable()) {
            throw new EstadoCuentaInvalidoException(c.getNumeroCuenta(), c.getEstado());
        }
    }

    private void deshacer(Connection con) {
        try {
            con.rollback();
            log.debug("Rollback ejecutado: ningun saldo ni movimiento fue modificado");
        } catch (SQLException e) {
            log.error("Fallo el rollback", e);
        }
    }

    /** Monto > 0, maximo 2 decimales y dentro del limite de la columna. */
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

    /** Numero de cuenta: solo digitos, de 10 a 20. */
    private String validarNumero(String numero) throws OperacionBancariaException {
        String n = numero == null ? "" : numero.trim();
        if (!n.matches("\\d{10,20}")) {
            throw new OperacionBancariaException("El número de cuenta debe tener entre 10 y 20 dígitos.");
        }
        return n;
    }

    /** " - texto" para pegar a la descripcion, o "" si no escribio nada. */
    private String sufijo(String descripcion) {
        String d = descripcion == null ? "" : descripcion.trim();
        if (d.length() > MAX_DESCRIPCION) {
            d = d.substring(0, MAX_DESCRIPCION);
        }
        return d.isEmpty() ? "" : " - " + d;
    }
}
