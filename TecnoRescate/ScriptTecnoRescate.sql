
DROP DATABASE IF EXISTS tecnorescate;
CREATE DATABASE tecnorescate
CHARACTER SET utf8mb4
COLLATE utf8mb4_spanish_ci;

USE tecnorescate;


CREATE TABLE solicitante (
    codigo      VARCHAR(9)   NOT NULL,
    nombre      VARCHAR(100) NOT NULL,
    correo      VARCHAR(100) NOT NULL,

    CONSTRAINT pk_solicitante PRIMARY KEY (codigo),
    CONSTRAINT ck_solicitante_codigo
        CHECK (codigo REGEXP '^ENT-[0-9]{4}$'),
    CONSTRAINT uq_solicitante_correo UNIQUE (correo)
);

CREATE TABLE orden_recuperacion (
    codigo              VARCHAR(8)   NOT NULL,
    descripcion         VARCHAR(255) NOT NULL,
    cantidad_equipos    INT          NOT NULL,
    estado              VARCHAR(20)  NOT NULL DEFAULT 'Pendiente',
    solicitante_codigo  VARCHAR(9)   NOT NULL,
    tipo                VARCHAR(20)  NOT NULL,

    CONSTRAINT pk_orden_recuperacion PRIMARY KEY (codigo),
    CONSTRAINT fk_orden_solicitante
        FOREIGN KEY (solicitante_codigo)
        REFERENCES solicitante (codigo),
    CONSTRAINT ck_orden_codigo
        CHECK (codigo REGEXP '^REC-[0-9]{4}$'),
    CONSTRAINT ck_orden_cantidad
        CHECK (cantidad_equipos BETWEEN 1 AND 100),
    CONSTRAINT ck_orden_estado
        CHECK (estado IN ('Pendiente', 'En proceso', 'Finalizada')),
    CONSTRAINT ck_orden_tipo
        CHECK (tipo IN ('DISCO', 'MEMORIA'))
);

CREATE TABLE recuperacion_disco (
    codigo      VARCHAR(8)  NOT NULL,
    gigabytes   INT         NOT NULL,
    prioridad   VARCHAR(20) NOT NULL,

    CONSTRAINT pk_recuperacion_disco PRIMARY KEY (codigo),
    CONSTRAINT fk_disco_orden
        FOREIGN KEY (codigo)
        REFERENCES orden_recuperacion (codigo),
    CONSTRAINT ck_disco_gigabytes
        CHECK (gigabytes BETWEEN 1 AND 500),
    CONSTRAINT ck_disco_prioridad
        CHECK (prioridad IN ('Normal', 'Urgente'))
);

CREATE TABLE recuperacion_memoria (
    codigo      VARCHAR(8)  NOT NULL,
    medio       VARCHAR(10) NOT NULL,
    entrega     VARCHAR(20) NOT NULL,

    CONSTRAINT pk_recuperacion_memoria PRIMARY KEY (codigo),
    CONSTRAINT fk_memoria_orden
        FOREIGN KEY (codigo)
        REFERENCES orden_recuperacion (codigo),
    CONSTRAINT ck_memoria_medio
        CHECK (medio IN ('USB', 'SD')),
    CONSTRAINT ck_memoria_entrega
        CHECK (entrega IN ('Digital', 'Copia física'))
);

INSERT INTO solicitante (codigo, nombre, correo) VALUES
('ENT-0001', 'Empresa Soluciones Digitales', 'contacto@soluciones.cl'),
('ENT-0002', 'Comercial Los Robles', 'contacto@losrobles.cl'),
('ENT-0003', 'Servicios Tecnológicos Norte', 'soporte@tecnorte.cl');

INSERT INTO orden_recuperacion
(codigo, descripcion, cantidad_equipos, estado, solicitante_codigo, tipo)
VALUES
('REC-0001', 'Recuperación de archivos de discos duros', 2, 'Pendiente', 'ENT-0001', 'DISCO'),
('REC-0002', 'Recuperación de información desde tarjetas SD', 3, 'En proceso', 'ENT-0002', 'MEMORIA');

INSERT INTO recuperacion_disco (codigo, gigabytes, prioridad)
VALUES ('REC-0001', 10, 'Urgente');


INSERT INTO recuperacion_memoria (codigo, medio, entrega)
VALUES ('REC-0002', 'SD', 'Copia física');

DROP USER IF EXISTS 'tecnorescate'@'localhost';

CREATE USER 'tecnorescate'@'localhost'
IDENTIFIED BY 'TecnoRescate2026!';

GRANT ALL PRIVILEGES ON tecnorescate.*
TO 'tecnorescate'@'localhost';

FLUSH PRIVILEGES;


USE tecnorescate;

SHOW TABLES;

SELECT * FROM solicitante;
SELECT * FROM orden_recuperacion;
SELECT * FROM recuperacion_disco;
SELECT * FROM recuperacion_memoria;

SELECT user, host
FROM mysql.user
WHERE user = 'tecnorescate';


-- esto es para verificar dentro del usuario que se crea en MySQL

USE tecnorescate;

SELECT * FROM solicitante;
SELECT * FROM orden_recuperacion;
SELECT * FROM recuperacion_disco;
SELECT * FROM recuperacion_memoria;




