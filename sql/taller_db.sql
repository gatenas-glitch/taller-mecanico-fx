-- Script de base de datos: Taller mecánico (MySQL 8)
DROP DATABASE IF EXISTS taller_db;
CREATE DATABASE taller_db CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE taller_db;

CREATE TABLE vehiculo (
    patente      VARCHAR(6)   NOT NULL,
    marca        VARCHAR(40)  NOT NULL,
    modelo       VARCHAR(40)  NOT NULL,
    anio         INT          NOT NULL,
    propietario  VARCHAR(80)  NOT NULL,
    telefono     CHAR(9)      NOT NULL,
    CONSTRAINT pk_vehiculo PRIMARY KEY (patente),
    CONSTRAINT ck_vehiculo_anio CHECK (anio >= 1950)
);

CREATE TABLE orden_servicio (
    id                      INT            NOT NULL AUTO_INCREMENT,
    patente                 VARCHAR(6)     NOT NULL,
    tipo                    VARCHAR(12)    NOT NULL,
    fecha_ingreso           DATE           NOT NULL,
    fecha_entrega_estimada  DATE           NULL,
    descripcion             VARCHAR(255)   NOT NULL,
    estado                  VARCHAR(12)    NOT NULL DEFAULT 'PENDIENTE',
    costo_repuestos         DECIMAL(10,0)  NOT NULL DEFAULT 0,
    kilometraje             INT            NULL,
    tarifa_fija             DECIMAL(10,0)  NULL,
    horas_trabajo           DECIMAL(5,1)   NULL,
    valor_hora              DECIMAL(10,0)  NULL,
    CONSTRAINT pk_orden PRIMARY KEY (id),
    CONSTRAINT fk_orden_vehiculo FOREIGN KEY (patente) REFERENCES vehiculo (patente)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_orden_tipo   CHECK (tipo IN ('MANTENCION', 'REPARACION')),
    CONSTRAINT ck_orden_estado CHECK (estado IN ('PENDIENTE', 'EN_PROCESO', 'TERMINADA', 'ENTREGADA')),
    CONSTRAINT ck_orden_fechas CHECK (fecha_entrega_estimada IS NULL OR fecha_entrega_estimada >= fecha_ingreso),
    CONSTRAINT ck_orden_montos CHECK (costo_repuestos >= 0),
    CONSTRAINT ck_orden_subtipo CHECK (
        (tipo = 'MANTENCION' AND kilometraje >= 0 AND tarifa_fija >= 0) OR
        (tipo = 'REPARACION' AND horas_trabajo > 0 AND valor_hora >= 0)
    )
);

-- Datos de prueba
INSERT INTO vehiculo VALUES
 ('BBCL23', 'Toyota',    'Yaris',   2018, 'María González', '912345678'),
 ('KXPT45', 'Chevrolet', 'Sail',    2021, 'Pedro Soto',     '987654321'),
 ('FH2391', 'Nissan',    'V16',     2009, 'Ana Rojas',      '956781234');

INSERT INTO orden_servicio
 (patente, tipo, fecha_ingreso, fecha_entrega_estimada, descripcion, estado, costo_repuestos, kilometraje, tarifa_fija, horas_trabajo, valor_hora)
VALUES
 ('BBCL23', 'MANTENCION', '2026-12-10', '2026-12-11', 'Mantención 60.000 km: aceite y filtros', 'TERMINADA', 45000, 60000, 35000, NULL, NULL),
 ('KXPT45', 'REPARACION', '2026-12-12', '2026-12-16', 'Cambio de pastillas y discos de freno', 'EN_PROCESO', 80000, NULL, NULL, 3.0, 18000),
 ('FH2391', 'REPARACION', '2026-12-14', NULL,         'Diagnóstico de ruido en caja de cambios', 'PENDIENTE', 0, NULL, NULL, 1.5, 18000);
