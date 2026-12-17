-- =====================================================================
--  BaseDatos.sql - Esquema de la API bancaria (PostgreSQL 16)
--  Entidades: persona, cliente (hereda de persona), cuenta, movimiento
-- =====================================================================

DROP TABLE IF EXISTS movimiento;
DROP TABLE IF EXISTS cuenta;
DROP TABLE IF EXISTS cliente;
DROP TABLE IF EXISTS persona;

CREATE TABLE persona (
    id              BIGSERIAL    PRIMARY KEY,
    nombre          VARCHAR(100) NOT NULL,
    genero          VARCHAR(20),
    edad            INTEGER      CHECK (edad BETWEEN 0 AND 150),
    identificacion  VARCHAR(20)  NOT NULL UNIQUE,
    direccion       VARCHAR(200),
    telefono        VARCHAR(20)
);

-- Herencia JOINED: cliente comparte la PK de persona
CREATE TABLE cliente (
    persona_id  BIGINT       PRIMARY KEY REFERENCES persona (id) ON DELETE CASCADE,
    cliente_id  VARCHAR(50)  NOT NULL UNIQUE,
    contrasena  VARCHAR(100) NOT NULL,   -- hash BCrypt
    estado      BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE cuenta (
    id                BIGSERIAL      PRIMARY KEY,
    numero_cuenta     VARCHAR(20)    NOT NULL UNIQUE,
    tipo_cuenta       VARCHAR(20)    NOT NULL CHECK (tipo_cuenta IN ('AHORROS', 'CORRIENTE')),
    saldo_inicial     NUMERIC(15, 2) NOT NULL CHECK (saldo_inicial >= 0),
    saldo_disponible  NUMERIC(15, 2) NOT NULL CHECK (saldo_disponible >= 0),
    estado            BOOLEAN        NOT NULL DEFAULT TRUE,
    cliente_id        BIGINT         NOT NULL REFERENCES cliente (persona_id) ON DELETE CASCADE
);

CREATE TABLE movimiento (
    id               BIGSERIAL      PRIMARY KEY,
    fecha            TIMESTAMP      NOT NULL,
    tipo_movimiento  VARCHAR(20)    NOT NULL CHECK (tipo_movimiento IN ('DEPOSITO', 'RETIRO')),
    valor            NUMERIC(15, 2) NOT NULL,
    saldo            NUMERIC(15, 2) NOT NULL,
    cuenta_id        BIGINT         NOT NULL REFERENCES cuenta (id) ON DELETE CASCADE
);

CREATE INDEX idx_cuenta_cliente      ON cuenta (cliente_id);
CREATE INDEX idx_movimiento_cuenta   ON movimiento (cuenta_id, fecha);
