-- =====================================================================
-- PARKYPRO - Script de base de datos (PostgreSQL)
-- Coincide 1 a 1 con las entidades de com.example.ejercicio.domain
--
-- Pasos:
--   1) Desde otra base (ej. "postgres"), en pgAdmin o psql:
--        DROP DATABASE IF EXISTS parkypro;
--        CREATE DATABASE parkypro ENCODING 'UTF8';
--   2) Conectarse a "parkypro" y ejecutar TODO este script.
--   3) Arrancar la aplicación.
--
-- Usuarios de prueba (la contraseña está en texto plano; la aplicación
-- la convierte a BCrypt automáticamente en el primer inicio de sesión):
--   admin@parkypro.com        / admin123   (ADMINISTRADOR)
--   controlador@parkypro.com  / control123 (CONTROLADOR)
-- =====================================================================


-- ---------------------------------------------------------------------
-- CATÁLOGOS
-- ---------------------------------------------------------------------

CREATE TABLE rol (
    id_rol      SERIAL       PRIMARY KEY,
    nombre_rol  VARCHAR(20)  NOT NULL,
    estado_rol  BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_rol_nombre UNIQUE (nombre_rol)
);

-- La columna de estado se llama estado_vehiculo (así la mapea TipoVehiculo.java)
CREATE TABLE tipo_vehiculo (
    id_tipo_vehiculo      SERIAL       PRIMARY KEY,
    nombre_tipo_vehiculo  VARCHAR(20)  NOT NULL,
    estado_vehiculo       BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_tipo_vehiculo_nombre UNIQUE (nombre_tipo_vehiculo)
);

CREATE TABLE metodo_pago (
    id_metodo_pago      SERIAL       PRIMARY KEY,
    nombre_metodo_pago  VARCHAR(20)  NOT NULL,
    estado_metodo_pago  BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_metodo_pago_nombre UNIQUE (nombre_metodo_pago)
);

CREATE TABLE servicio_parqueadero (
    id_servicio_parqueadero           SERIAL         PRIMARY KEY,
    nombre_servicio_parqueadero       VARCHAR(30)    NOT NULL,
    id_tipo_vehiculo                  INTEGER        REFERENCES tipo_vehiculo (id_tipo_vehiculo) ON DELETE RESTRICT,
    descripcion_servicio_parqueadero  VARCHAR(200)   NOT NULL,
    tipo_cobro                        VARCHAR(10)    NOT NULL,
    costo_servicio_parqueadero        NUMERIC(12,2)  NOT NULL,
    estado_servicio_parqueadero       BOOLEAN        NOT NULL DEFAULT TRUE,
    CONSTRAINT ck_servicio_parqueadero_tipo_cobro CHECK (tipo_cobro IN ('HORA', 'DIA', 'MES')),
    CONSTRAINT ck_servicio_parqueadero_costo      CHECK (costo_servicio_parqueadero >= 0)
);

CREATE TABLE servicio_lavado (
    id_servicio_lavado           SERIAL         PRIMARY KEY,
    nombre_servicio_lavado       VARCHAR(30)    NOT NULL,
    id_tipo_vehiculo             INTEGER        REFERENCES tipo_vehiculo (id_tipo_vehiculo) ON DELETE RESTRICT,
    descripcion_servicio_lavado  VARCHAR(200)   NOT NULL,
    costo_servicio_lavado        NUMERIC(12,2)  NOT NULL,
    estado_servicio_lavado       BOOLEAN        NOT NULL DEFAULT TRUE,
    CONSTRAINT ck_servicio_lavado_costo CHECK (costo_servicio_lavado >= 0)
);


-- ---------------------------------------------------------------------
-- PERSONAS
-- ---------------------------------------------------------------------

-- Administradores, controladores y clientes. Se inicia sesión con correo_usuario.
-- contrasenia admite texto plano o BCrypt (60 caracteres), por eso VARCHAR(255).
CREATE TABLE usuario (
    id_usuario        SERIAL        PRIMARY KEY,
    tipo_documento    VARCHAR(20),
    nombre_usuario    VARCHAR(20),
    apellido_usuario  VARCHAR(20),
    numero_celular    VARCHAR(20),
    correo_usuario    VARCHAR(100)  NOT NULL,
    id_rol            INTEGER       REFERENCES rol (id_rol) ON DELETE RESTRICT,
    contrasenia       VARCHAR(255)  NOT NULL,
    estado_usuario    BOOLEAN       NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_usuario_correo UNIQUE (correo_usuario)
);

-- La llave es el número de documento (se escribe en el formulario, no es autoincremental)
CREATE TABLE cliente (
    no_documento_cliente  INTEGER  PRIMARY KEY,
    id_usuario            INTEGER  NOT NULL REFERENCES usuario (id_usuario) ON DELETE RESTRICT,
    CONSTRAINT uq_cliente_usuario UNIQUE (id_usuario)
);

CREATE TABLE limpiador (
    id_limpiador                SERIAL        PRIMARY KEY,
    tipo_documento_limpiador    VARCHAR(20)   NOT NULL,
    numero_documento_limpiador  VARCHAR(20)   NOT NULL,
    nombre_limpiador            VARCHAR(20)   NOT NULL,
    apellido_limpiador          VARCHAR(20)   NOT NULL,
    numero_celular_limpiador    VARCHAR(20)   NOT NULL,
    correo_limpiador            VARCHAR(100)  NOT NULL,
    estado_limpiador            BOOLEAN       NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_limpiador_correo    UNIQUE (correo_limpiador),
    CONSTRAINT uq_limpiador_documento UNIQUE (tipo_documento_limpiador, numero_documento_limpiador)
);


-- ---------------------------------------------------------------------
-- VEHÍCULOS Y RESERVAS
-- ---------------------------------------------------------------------

-- no_documento_cliente es opcional: vehículos de personas no registradas
CREATE TABLE vehiculo (
    placa_vehiculo        VARCHAR(10)  PRIMARY KEY,
    no_documento_cliente  INTEGER      REFERENCES cliente (no_documento_cliente) ON DELETE RESTRICT,
    id_tipo_vehiculo      INTEGER      REFERENCES tipo_vehiculo (id_tipo_vehiculo) ON DELETE RESTRICT,
    color_vehiculo        VARCHAR(11),
    marca_vehiculo        VARCHAR(20),
    modelo_vehiculo       VARCHAR(20),
    estado_vehiculo       BOOLEAN      NOT NULL DEFAULT TRUE
);

-- estado_reserva: 1 = en el parqueadero, 2 = finalizada, 0 = anulada
-- id_limpiador: quién hace el lavado; solo puede tener valor si hay servicio de lavado
CREATE TABLE reserva (
    id_reserva               SERIAL       PRIMARY KEY,
    no_documento_cliente     INTEGER      REFERENCES cliente (no_documento_cliente) ON DELETE RESTRICT,
    placa_vehiculo           VARCHAR(10)  NOT NULL REFERENCES vehiculo (placa_vehiculo) ON DELETE RESTRICT,
    id_usuario_registra      INTEGER      NOT NULL REFERENCES usuario (id_usuario) ON DELETE RESTRICT,
    fecha                    DATE         NOT NULL,
    hora_entrada             TIME         NOT NULL,
    hora_salida              TIME,
    id_servicio_parqueadero  INTEGER      NOT NULL REFERENCES servicio_parqueadero (id_servicio_parqueadero) ON DELETE RESTRICT,
    id_servicio_lavado       INTEGER      REFERENCES servicio_lavado (id_servicio_lavado) ON DELETE RESTRICT,
    id_limpiador             INTEGER      REFERENCES limpiador (id_limpiador) ON DELETE RESTRICT,
    estado_reserva           SMALLINT     NOT NULL DEFAULT 1,
    CONSTRAINT ck_reserva_estado      CHECK (estado_reserva IN (0, 1, 2)),
    CONSTRAINT ck_reserva_horas       CHECK (hora_salida IS NULL OR hora_salida > hora_entrada),
    CONSTRAINT ck_reserva_limpiador   CHECK (id_limpiador IS NULL OR id_servicio_lavado IS NOT NULL)
);

-- Un comprobante por reserva. Si se borra la reserva, se borra su comprobante.
CREATE TABLE comprobante_pago (
    id_comprobante_pago  SERIAL   PRIMARY KEY,
    id_reserva           INTEGER  NOT NULL REFERENCES reserva (id_reserva) ON DELETE CASCADE,
    id_metodo_pago       INTEGER  NOT NULL REFERENCES metodo_pago (id_metodo_pago) ON DELETE RESTRICT,
    CONSTRAINT uq_comprobante_reserva UNIQUE (id_reserva)
);


-- ---------------------------------------------------------------------
-- ÍNDICES (consultas frecuentes del dashboard y del historial)
-- ---------------------------------------------------------------------
CREATE INDEX ix_reserva_placa_estado ON reserva (placa_vehiculo, estado_reserva);
CREATE INDEX ix_reserva_fecha        ON reserva (fecha);
CREATE INDEX ix_reserva_cliente      ON reserva (no_documento_cliente);
CREATE INDEX ix_reserva_limpiador    ON reserva (id_limpiador);
CREATE INDEX ix_vehiculo_cliente     ON vehiculo (no_documento_cliente);
CREATE INDEX ix_vehiculo_tipo        ON vehiculo (id_tipo_vehiculo);


-- ---------------------------------------------------------------------
-- DATOS INICIALES
-- ---------------------------------------------------------------------

INSERT INTO rol (nombre_rol) VALUES
    ('ADMINISTRADOR'),
    ('CONTROLADOR'),
    ('CLIENTE');

INSERT INTO tipo_vehiculo (nombre_tipo_vehiculo) VALUES
    ('Carro'),
    ('Moto');

INSERT INTO metodo_pago (nombre_metodo_pago) VALUES
    ('Efectivo'),
    ('Tarjeta'),
    ('Nequi');

INSERT INTO usuario (tipo_documento, nombre_usuario, apellido_usuario, numero_celular,
                     correo_usuario, id_rol, contrasenia) VALUES
    ('CC', 'Admin',   'ParkyPro', '3000000000', 'admin@parkypro.com',
        (SELECT id_rol FROM rol WHERE nombre_rol = 'ADMINISTRADOR'), 'admin123'),
    ('CC', 'Control', 'ParkyPro', '3000000001', 'controlador@parkypro.com',
        (SELECT id_rol FROM rol WHERE nombre_rol = 'CONTROLADOR'),   'control123');

INSERT INTO servicio_parqueadero (nombre_servicio_parqueadero, id_tipo_vehiculo,
                                  descripcion_servicio_parqueadero, tipo_cobro, costo_servicio_parqueadero) VALUES
    ('Carro por hora', (SELECT id_tipo_vehiculo FROM tipo_vehiculo WHERE nombre_tipo_vehiculo = 'Carro'),
        'Parqueadero de carro cobrado por hora', 'HORA', 4000),
    ('Carro por día',  (SELECT id_tipo_vehiculo FROM tipo_vehiculo WHERE nombre_tipo_vehiculo = 'Carro'),
        'Parqueadero de carro por todo el día', 'DIA', 25000),
    ('Carro por mes',  (SELECT id_tipo_vehiculo FROM tipo_vehiculo WHERE nombre_tipo_vehiculo = 'Carro'),
        'Mensualidad de parqueadero para carro', 'MES', 250000),
    ('Moto por hora',  (SELECT id_tipo_vehiculo FROM tipo_vehiculo WHERE nombre_tipo_vehiculo = 'Moto'),
        'Parqueadero de moto cobrado por hora', 'HORA', 2000),
    ('Moto por día',   (SELECT id_tipo_vehiculo FROM tipo_vehiculo WHERE nombre_tipo_vehiculo = 'Moto'),
        'Parqueadero de moto por todo el día', 'DIA', 10000),
    ('Moto por mes',   (SELECT id_tipo_vehiculo FROM tipo_vehiculo WHERE nombre_tipo_vehiculo = 'Moto'),
        'Mensualidad de parqueadero para moto', 'MES', 90000);

INSERT INTO servicio_lavado (nombre_servicio_lavado, id_tipo_vehiculo,
                             descripcion_servicio_lavado, costo_servicio_lavado) VALUES
    ('Lavado básico carro',   (SELECT id_tipo_vehiculo FROM tipo_vehiculo WHERE nombre_tipo_vehiculo = 'Carro'),
        'Lavado exterior con agua y jabón', 20000),
    ('Lavado completo carro', (SELECT id_tipo_vehiculo FROM tipo_vehiculo WHERE nombre_tipo_vehiculo = 'Carro'),
        'Lavado exterior, interior y aspirado', 35000),
    ('Lavado moto',           (SELECT id_tipo_vehiculo FROM tipo_vehiculo WHERE nombre_tipo_vehiculo = 'Moto'),
        'Lavado general de la moto', 12000);

INSERT INTO limpiador (tipo_documento_limpiador, numero_documento_limpiador, nombre_limpiador,
                       apellido_limpiador, numero_celular_limpiador, correo_limpiador) VALUES
    ('CC', '1001001001', 'Carlos', 'Gómez', '3101112233', 'carlos.gomez@parkypro.com'),
    ('CC', '1002002002', 'Laura',  'Pérez', '3104445566', 'laura.perez@parkypro.com');
