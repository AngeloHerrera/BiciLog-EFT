DROP DATABASE IF EXISTS bicilog;
CREATE DATABASE bicilog CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE bicilog;

CREATE TABLE tipo_orden (
    id_tipo INT NOT NULL,
    descripcion VARCHAR(30) NOT NULL,
    CONSTRAINT pk_tipo_orden PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_orden_desc UNIQUE (descripcion)
);

CREATE TABLE remitente (
    codigo VARCHAR(8) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(120) NOT NULL,
    CONSTRAINT pk_remitente PRIMARY KEY (codigo),
    CONSTRAINT uq_remitente_correo UNIQUE (correo)
);

CREATE TABLE orden_envio (
    codigo VARCHAR(8) NOT NULL,
    id_tipo INT NOT NULL,
    codigo_remitente VARCHAR(8) NOT NULL,
    descripcion VARCHAR(200) NOT NULL,
    cantidad_envios INT NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'Pendiente',
    kilometros INT NULL,
    prioridad VARCHAR(20) NULL,
    tamano VARCHAR(20) NULL,
    proteccion VARCHAR(20) NULL,
    CONSTRAINT pk_orden_envio PRIMARY KEY (codigo),
    CONSTRAINT fk_orden_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_orden(id_tipo) ON DELETE RESTRICT,
    CONSTRAINT fk_orden_remitente FOREIGN KEY (codigo_remitente) REFERENCES remitente(codigo) ON DELETE RESTRICT,
    CONSTRAINT ck_orden_cantidad CHECK (cantidad_envios BETWEEN 1 AND 100),
    CONSTRAINT ck_orden_estado CHECK (estado IN ('Pendiente', 'En proceso', 'Finalizada')),
    CONSTRAINT ck_orden_km CHECK (kilometros IS NULL OR (kilometros BETWEEN 1 AND 500))
);

INSERT INTO tipo_orden (id_tipo, descripcion) VALUES
(1, 'EnvioDocumentos'),
(2, 'EnvioPaquete');

INSERT INTO remitente (codigo, nombre, correo) VALUES
('ENT-0001', 'Estudio Jurídico Andino', 'contacto@estudioandino.cl'),
('ENT-0002', 'Taller Gráfico Mapocho', 'envios@tallermapocho.cl');

INSERT INTO orden_envio (codigo, id_tipo, codigo_remitente, descripcion, cantidad_envios, estado, kilometros, prioridad, tamano, proteccion) VALUES
('ENV-0001', 1, 'ENT-0001', 'Contratos notariales urgentes', 2, 'Pendiente', 10, 'urgente', NULL, NULL),
('ENV-0002', 2, 'ENT-0002', 'Cajas de folletos impresos', 3, 'En proceso', NULL, NULL, 'mediano', 'reforzada');
