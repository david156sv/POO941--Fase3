-- phpMyAdmin SQL Dump (modificado)
-- Base de datos: `banco_udb`
-- Cambios:
--   * La tabla `cliente` ahora se llama `usuario` (id_usuario, codigo_usuario).
--   * En `cuenta_bancaria` el campo `id_cliente` ahora es `id_usuario`.
--   * Nueva tabla `rol` (Administrador, Cajero, Cliente) relacionada con `usuario`
--     por medio del campo `usuario`.`id_rol` (llave foránea).
--   * Nuevo campo `usuario`.`clave`: la contraseña del usuario para iniciar sesión
--     en el proyecto web. Se guarda cifrada con SHA-256 (64 caracteres), nunca en
--     texto normal. El campo `correo` ahora es obligatorio y único porque es el
--     usuario con el que se inicia sesión.
--   * Se agregan un usuario Administrador y uno Cajero para poder probar los 3 roles.
--
--   Usuarios de prueba (correo / contraseña):
--     Administrador: admin@bancoudb.com   / Admin123
--     Cajero:        cajero@bancoudb.com  / Cajero123
--     Clientes:      su correo            / Cliente123   (ej. juan.perez@correo.com)
--
--   Para cambiar la contraseña de un usuario desde phpMyAdmin:
--     UPDATE usuario SET clave = SHA2('NuevaClave', 256) WHERE correo = 'correo@x.com';
-- Servidor original: 10.4.32-MariaDB (XAMPP)

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `banco_udb`
--
CREATE DATABASE IF NOT EXISTS `banco_udb` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `banco_udb`;

--
-- Se borran las tablas anteriores (si existen) para poder importar el script
-- aunque la base ya tenga datos. El orden respeta las llaves foráneas.
--
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS `movimiento`;
DROP TABLE IF EXISTS `cuenta_bancaria`;
DROP TABLE IF EXISTS `usuario`;
DROP TABLE IF EXISTS `cliente`;
DROP TABLE IF EXISTS `rol`;
SET FOREIGN_KEY_CHECKS = 1;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `rol`
--

CREATE TABLE `rol` (
  `id_rol` int(11) NOT NULL,
  `rol` enum('Administrador','Cajero','Cliente') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `rol`
--

INSERT INTO `rol` (`id_rol`, `rol`) VALUES
(1, 'Administrador'),
(2, 'Cajero'),
(3, 'Cliente');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `usuario`
--

CREATE TABLE `usuario` (
  `id_usuario` int(11) NOT NULL,
  `codigo_usuario` varchar(10) NOT NULL,
  `dui` char(10) NOT NULL,
  `nombre_completo` varchar(100) NOT NULL,
  `telefono` varchar(15) DEFAULT NULL,
  `correo` varchar(100) NOT NULL,
  `clave` char(64) NOT NULL COMMENT 'Contraseña del usuario cifrada con SHA-256 (64 caracteres hexadecimales)',
  `direccion` varchar(200) DEFAULT NULL,
  `estado` enum('Activo','Inactivo','Bloqueado') NOT NULL DEFAULT 'Activo',
  `id_rol` int(11) NOT NULL DEFAULT 3,
  `permisos_paginas` int unsigned DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `usuario`
-- (los registros que existían quedan con el rol 3 = Cliente y contraseña Cliente123)
-- SHA2('texto', 256) es la función de MySQL que cifra la contraseña con SHA-256;
-- da el mismo resultado que Seguridad.cifrarClave() del proyecto web.
--

INSERT INTO `usuario` (`id_usuario`, `codigo_usuario`, `dui`, `nombre_completo`, `telefono`, `correo`, `clave`, `direccion`, `estado`, `id_rol`) VALUES
(1, 'CLI-0001', '01234567-8', 'Juan Carlos Pérez López', '7000-0001', 'juan.perez@correo.com', SHA2('Cliente123', 256), 'San Salvador, Col. Escalón', 'Activo', 3),
(2, 'CLI-0002', '02345678-9', 'María Fernanda Gómez', '7000-0002', 'maria.gomez@correo.com', SHA2('Cliente123', 256), 'Santa Tecla, La Libertad', 'Activo', 3),
(3, 'CLI-0003', '03456789-0', 'Carlos Alberto Martínez', '7000-0003', 'carlos.m@correo.com', SHA2('Cliente123', 256), 'Soyapango, San Salvador', 'Activo', 3),
(4, 'CLI-0004', '04567890-1', 'Ana Lucía Hernández', '7000-0004', 'ana.h@correo.com', SHA2('Cliente123', 256), 'Santa Ana, Centro', 'Activo', 3),
(7, 'CLI-0005', '01234567-3', 'Jose Mendez', '7055-5312', 'josemendez@gmail.com', SHA2('Cliente123', 256), 'Cojutepeque, Cuscatlan', 'Inactivo', 3),
(9, 'CLI-0006', '02234569-7', 'Jonathan Felix Segura Reyes', '7599-2366', 'jonafelixsegura@gmail.com', SHA2('Cliente123', 256), 'San Martin, El salvador', 'Activo', 3),
(10, 'CLI-0007', '05234889-9', 'Orlando Florida Fernandez', '2325-5596', 'orlado@gmail.com', SHA2('Cliente123', 256), 'Cojutepeque, Cuscatlan', 'Activo', 3),
(11, 'ADM-0001', '09000001-1', 'Administrador del Sistema', '2200-0001', 'admin@bancoudb.com', SHA2('Admin123', 256), 'San Salvador, Oficina central', 'Activo', 1),
(12, 'CAJ-0001', '09000002-2', 'Cajero de Ventanilla', '2200-0002', 'cajero@bancoudb.com', SHA2('Cajero123', 256), 'San Salvador, Agencia centro', 'Activo', 2);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `cuenta_bancaria`
--

CREATE TABLE `cuenta_bancaria` (
  `id_cuenta` int(11) NOT NULL,
  `numero_cuenta` varchar(20) NOT NULL,
  `id_usuario` int(11) NOT NULL,
  `tipo_cuenta` enum('Ahorro','Corriente') NOT NULL DEFAULT 'Ahorro',
  `saldo` decimal(12,2) NOT NULL DEFAULT 0.00,
  `fecha_apertura` date NOT NULL DEFAULT (CURRENT_DATE),
  `estado` enum('Activa','Inactiva','Bloqueada') NOT NULL DEFAULT 'Activa'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `cuenta_bancaria`
--

INSERT INTO `cuenta_bancaria` (`id_cuenta`, `numero_cuenta`, `id_usuario`, `tipo_cuenta`, `saldo`, `fecha_apertura`, `estado`) VALUES
(1, '100000000001', 1, 'Ahorro', 500.00, '2026-10-23', 'Bloqueada'),
(2, '100000000002', 1, 'Corriente', 1525.50, '2026-10-23', 'Activa'),
(3, '100000000003', 2, 'Ahorro', 250.75, '2026-10-23', 'Activa'),
(4, '100000000004', 9, 'Corriente', 2999.00, '2026-10-23', 'Activa'),
(5, '100000000005', 4, 'Ahorro', 157.99, '2026-10-31', 'Activa'),
(8, '100000000006', 9, 'Ahorro', 299.60, '2026-10-31', 'Activa'),
(9, '100000000007', 3, 'Ahorro', 199.00, '2026-10-31', 'Activa'),
(10, '100000000008', 10, 'Ahorro', 300.00, '2026-10-31', 'Bloqueada');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `movimiento`
--

CREATE TABLE `movimiento` (
  `id_movimiento` int(11) NOT NULL,
  `id_cuenta` int(11) NOT NULL,
  `tipo_movimiento` enum('Depósito','Retiro','Transferencia') NOT NULL,
  `monto` decimal(12,2) NOT NULL,
  `fecha_hora` datetime NOT NULL DEFAULT current_timestamp(),
  `descripcion` varchar(200) DEFAULT NULL,
  `saldo_resultante` decimal(12,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `movimiento`
--

INSERT INTO `movimiento` (`id_movimiento`, `id_cuenta`, `tipo_movimiento`, `monto`, `fecha_hora`, `descripcion`, `saldo_resultante`) VALUES
(1, 2, 'Depósito', 25.00, '2026-11-11 03:18:07', 'Pago de internet', 1525.50),
(2, 4, 'Retiro', 500.00, '2026-11-11 03:18:49', 'Pago de alquiler', 1000.00),
(3, 8, 'Depósito', 299.60, '2026-11-11 03:37:33', 'Abono a cuenta de ahorro', 299.60),
(4, 5, 'Depósito', 22.99, '2026-11-11 03:55:38', 'Ahorro mensual', 57.99),
(5, 4, 'Retiro', 1000.00, '2026-11-11 04:05:18', 'Mora', 0.00),
(6, 4, 'Depósito', 2999.00, '2026-11-11 04:05:40', 'Pago de vehiculo', 2999.00),
(7, 5, 'Depósito', 100.00, '2026-11-19 01:04:35', 'Deposito variable', 157.99),
(8, 2, 'Depósito', 10.00, '2026-11-20 23:54:53', 'Prueba log4j', 1535.50),
(9, 2, 'Retiro', 10.00, '2026-11-20 23:54:53', 'Prueba log4j', 1525.50),
(10, 2, 'Transferencia', 10.00, '2026-11-20 23:54:53', 'Transferencia enviada a 100000000003 - Prueba log4j ida', 1515.50),
(11, 3, 'Transferencia', 10.00, '2026-11-20 23:54:53', 'Transferencia recibida de 100000000002 - Prueba log4j ida', 260.75),
(12, 3, 'Transferencia', 10.00, '2026-11-20 23:54:53', 'Transferencia enviada a 100000000002 - Prueba log4j regreso', 250.75),
(13, 2, 'Transferencia', 10.00, '2026-11-20 23:54:53', 'Transferencia recibida de 100000000003 - Prueba log4j regreso', 1525.50);

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `rol`
--
ALTER TABLE `rol`
  ADD PRIMARY KEY (`id_rol`),
  ADD UNIQUE KEY `rol` (`rol`);

--
-- Indices de la tabla `usuario`
--
ALTER TABLE `usuario`
  ADD PRIMARY KEY (`id_usuario`),
  ADD UNIQUE KEY `codigo_usuario` (`codigo_usuario`),
  ADD UNIQUE KEY `dui` (`dui`),
  ADD UNIQUE KEY `correo` (`correo`),
  ADD KEY `fk_usuario_rol` (`id_rol`);

--
-- Indices de la tabla `cuenta_bancaria`
--
ALTER TABLE `cuenta_bancaria`
  ADD PRIMARY KEY (`id_cuenta`),
  ADD UNIQUE KEY `numero_cuenta` (`numero_cuenta`),
  ADD KEY `fk_cuenta_usuario` (`id_usuario`);

--
-- Indices de la tabla `movimiento`
--
ALTER TABLE `movimiento`
  ADD PRIMARY KEY (`id_movimiento`),
  ADD KEY `fk_movimiento_cuenta` (`id_cuenta`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `rol`
--
ALTER TABLE `rol`
  MODIFY `id_rol` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT de la tabla `usuario`
--
ALTER TABLE `usuario`
  MODIFY `id_usuario` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT de la tabla `cuenta_bancaria`
--
ALTER TABLE `cuenta_bancaria`
  MODIFY `id_cuenta` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT de la tabla `movimiento`
--
ALTER TABLE `movimiento`
  MODIFY `id_movimiento` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=14;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `usuario`
--
ALTER TABLE `usuario`
  ADD CONSTRAINT `fk_usuario_rol` FOREIGN KEY (`id_rol`) REFERENCES `rol` (`id_rol`) ON UPDATE CASCADE;

--
-- Filtros para la tabla `cuenta_bancaria`
--
ALTER TABLE `cuenta_bancaria`
  ADD CONSTRAINT `fk_cuenta_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuario` (`id_usuario`) ON UPDATE CASCADE;

--
-- Filtros para la tabla `movimiento`
--
ALTER TABLE `movimiento`
  ADD CONSTRAINT `fk_movimiento_cuenta` FOREIGN KEY (`id_cuenta`) REFERENCES `cuenta_bancaria` (`id_cuenta`) ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
