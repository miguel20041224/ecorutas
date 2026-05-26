-- EcoRutas - Esquema inicial (PostgreSQL; compatible con MySQL ajustando SERIAL/BIGSERIAL)
-- Fase 1: persistencia relacional sin reemplazar estructuras en memoria del dominio.

CREATE TABLE IF NOT EXISTS roles (
    id          SERIAL PRIMARY KEY,
    codigo      VARCHAR(30) NOT NULL UNIQUE,
    nombre      VARCHAR(80) NOT NULL
);

CREATE TABLE IF NOT EXISTS usuarios (
    id              SERIAL PRIMARY KEY,
    username        VARCHAR(60) NOT NULL UNIQUE,
    email           VARCHAR(120) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    rol_id          INTEGER NOT NULL REFERENCES roles(id),
    activo          BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS clientes (
    documento       VARCHAR(30) PRIMARY KEY,
    nombre          VARCHAR(120) NOT NULL,
    edad            INTEGER NOT NULL,
    genero          VARCHAR(10),
    telefono        VARCHAR(30),
    correo          VARCHAR(120),
    tipo_cliente    VARCHAR(20) NOT NULL,
    usuario_id      INTEGER REFERENCES usuarios(id)
);

CREATE TABLE IF NOT EXISTS servicios (
    codigo              VARCHAR(20) PRIMARY KEY,
    nombre              VARCHAR(120) NOT NULL,
    precio_unitario     DECIMAL(12,2) NOT NULL,
    modo_calculo        VARCHAR(30) NOT NULL,
    cupo_max_cola       INTEGER NOT NULL DEFAULT 0,
    categoria           VARCHAR(30) NOT NULL,
    estado              VARCHAR(20) NOT NULL DEFAULT 'ACTIVO',
    disponible          BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS paquetes (
    codigo              VARCHAR(20) PRIMARY KEY,
    destino             VARCHAR(120) NOT NULL,
    duracion_dias       INTEGER NOT NULL,
    tipo                VARCHAR(20) NOT NULL,
    precio_por_persona  DECIMAL(12,2) NOT NULL,
    plazas_totales      INTEGER NOT NULL,
    plazas_disponibles  INTEGER NOT NULL,
    fecha_salida_fija   DATE
);

CREATE TABLE IF NOT EXISTS paquete_servicios (
    codigo_paquete      VARCHAR(20) NOT NULL REFERENCES paquetes(codigo) ON DELETE CASCADE,
    codigo_servicio     VARCHAR(20) NOT NULL REFERENCES servicios(codigo),
    cantidad            INTEGER NOT NULL DEFAULT 1,
    incluido_en_base    BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (codigo_paquete, codigo_servicio)
);

CREATE TABLE IF NOT EXISTS reservas (
    id                  SERIAL PRIMARY KEY,
    documento_cliente   VARCHAR(30) NOT NULL REFERENCES clientes(documento),
    codigo_paquete      VARCHAR(20) NOT NULL REFERENCES paquetes(codigo),
    cantidad_personas   INTEGER NOT NULL,
    estado              VARCHAR(20) NOT NULL,
    monto_bruto         DECIMAL(12,2) NOT NULL,
    monto_descuento     DECIMAL(12,2) NOT NULL,
    monto_total         DECIMAL(12,2) NOT NULL,
    dias_antelacion     INTEGER NOT NULL,
    porcentaje_promo    DECIMAL(5,2) NOT NULL,
    fecha_salida        DATE NOT NULL,
    medio_pago          VARCHAR(30),
    monto_pagado        DECIMAL(12,2) NOT NULL DEFAULT 0,
    creado_en           TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS reserva_servicios (
    id_reserva          INTEGER NOT NULL REFERENCES reservas(id) ON DELETE CASCADE,
    codigo_servicio     VARCHAR(20) NOT NULL REFERENCES servicios(codigo),
    cantidad            INTEGER NOT NULL DEFAULT 1,
    monto_linea         DECIMAL(12,2) NOT NULL,
    PRIMARY KEY (id_reserva, codigo_servicio)
);

CREATE TABLE IF NOT EXISTS pagos (
    id              SERIAL PRIMARY KEY,
    id_reserva      INTEGER NOT NULL REFERENCES reservas(id),
    medio_pago      VARCHAR(30) NOT NULL,
    monto           DECIMAL(12,2) NOT NULL,
    registrado_en   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS historial_eventos (
    id              SERIAL PRIMARY KEY,
    entidad         VARCHAR(40) NOT NULL,
    entidad_id      VARCHAR(60) NOT NULL,
    accion          VARCHAR(40) NOT NULL,
    detalle         TEXT,
    usuario_id      INTEGER REFERENCES usuarios(id),
    creado_en       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS solicitudes_atencion (
    id              SERIAL PRIMARY KEY,
    tipo            VARCHAR(40) NOT NULL,
    descripcion     TEXT NOT NULL,
    id_reserva      INTEGER,
    atendida        BOOLEAN NOT NULL DEFAULT FALSE,
    creado_en       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO roles (codigo, nombre) VALUES
    ('ADMIN', 'Administrador'),
    ('EMPLEADO', 'Empleado'),
    ('CLIENTE', 'Cliente')
ON CONFLICT DO NOTHING;
