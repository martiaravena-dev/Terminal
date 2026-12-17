-- Base de datos para la aplicación Registro de Buses.
-- Ejecutar en Laragon (HeidiSQL, phpMyAdmin o consola MySQL):
--   mysql -u root < database/terminal_buses.sql

CREATE DATABASE IF NOT EXISTS terminal_buses
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE terminal_buses;

CREATE TABLE IF NOT EXISTS buses (
    id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    patente        VARCHAR(8)      NOT NULL,
    conductor      VARCHAR(80)     NOT NULL,
    edad_conductor TINYINT UNSIGNED NOT NULL,
    tipo_micro     ENUM('MICRO_ORUGA', 'MICRO_CORTA', 'MICRO_ESTANDAR') NOT NULL,
    electrico      BOOLEAN         NOT NULL DEFAULT FALSE,
    PRIMARY KEY (id),
    UNIQUE KEY uk_buses_patente (patente),
    CONSTRAINT chk_buses_edad CHECK (edad_conductor BETWEEN 18 AND 75)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

-- El id autoincremental conserva el orden de registro aunque se cambie la
-- patente (clave única de negocio) durante una edición.

CREATE TABLE IF NOT EXISTS historial_buses (
    id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    tipo_evento    ENUM('REGISTRO', 'MODIFICACION', 'ELIMINACION') NOT NULL,
    patente        VARCHAR(8)      NOT NULL,
    conductor      VARCHAR(80)     NOT NULL,
    edad_conductor TINYINT UNSIGNED NOT NULL,
    tipo_micro     ENUM('MICRO_ORUGA', 'MICRO_CORTA', 'MICRO_ESTANDAR') NOT NULL,
    electrico      BOOLEAN         NOT NULL,
    fecha_evento   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_historial_patente (patente),
    KEY idx_historial_tipo (tipo_evento),
    KEY idx_historial_fecha (fecha_evento)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

-- Copia los datos del bus en cada evento. No tiene clave foránea a buses
-- porque el historial debe conservar los buses ya eliminados.

-- Migración: si la base ya tenía buses antes de crear el historial, se
-- agrega un evento REGISTRO por cada patente que aún no tenga uno.
INSERT INTO historial_buses
    (tipo_evento, patente, conductor, edad_conductor, tipo_micro, electrico)
SELECT 'REGISTRO', b.patente, b.conductor, b.edad_conductor, b.tipo_micro, b.electrico
FROM buses b
LEFT JOIN historial_buses h
    ON h.tipo_evento = 'REGISTRO'
   AND h.patente = b.patente
WHERE h.id IS NULL;
