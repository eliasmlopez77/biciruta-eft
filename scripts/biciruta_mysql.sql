--CREACION DATABASE BICIRUTADROP DATABASE IF EXISTS biciruta;
DROP
DATABASE IF EXISTS biciruta;
CREATE
DATABASE IF NOT EXISTS biciruta
    CHARACTER SET UTF8MB4 COLLATE UTF8MB4_UNICODE_CI;
USE
biciruta;
--SECCION DE CREACION DE TABLAS

CREATE TABLE tipo_bicicleta
(
    id_tipo     INT         NOT NULL,
    descripcion VARCHAR(30) NOT NULL,
    CONSTRAINT pk_tipo_bicicleta PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_bicicleta_desc UNIQUE (descripcion)
);


CREATE TABLE cliente
(
    rut      VARCHAR(12)  NOT NULL,
    nombre   VARCHAR(100) NOT NULL,
    telefono VARCHAR(9)   NOT NULL,
    correo   VARCHAR(120) NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut),
    CONSTRAINT uq_cliente_correo UNIQUE (correo)
);


CREATE TABLE bicicleta
(
    id_bicicleta  INT         NOT NULL AUTO_INCREMENT,
    codigo        VARCHAR(8)  NOT NULL,
    id_tipo       INT         NOT NULL,
    rut_cliente   VARCHAR(12) NOT NULL,
    marca         VARCHAR(60) NOT NULL,
    dias_arriendo INT         NOT NULL,
    estado        VARCHAR(20) NOT NULL DEFAULT 'RESERVADA',
    CONSTRAINT pk_bicicleta PRIMARY KEY (id_bicicleta),
    CONSTRAINT uq_bicicleta_codigo UNIQUE (codigo),
    CONSTRAINT ck_bicicleta_dias CHECK (dias_arriendo BETWEEN 1 AND 30),
    CONSTRAINT ck_bicicleta_estado CHECK (estado IN ('RESERVADA', 'EN_USO', 'DEVUELTA'))
);


CREATE TABLE bicicleta_convencional
(
    id_bicicleta     INT         NOT NULL,
    tipo_terreno     VARCHAR(20) NOT NULL,
    cantidad_cambios INT         NOT NULL,
    CONSTRAINT pk_bici_convencional PRIMARY KEY (id_bicicleta),
    CONSTRAINT ck_conv_terreno CHECK (tipo_terreno IN ('URBANA', 'MONTANA', 'RUTA')),
    CONSTRAINT ck_conv_cambios CHECK (cantidad_cambios BETWEEN 1 AND 24)
);


CREATE TABLE bicicleta_electrica
(
    id_bicicleta   INT NOT NULL,
    autonomia_km   INT NOT NULL,
    potencia_watts INT NOT NULL,
    CONSTRAINT pk_bici_electrica PRIMARY KEY (id_bicicleta),
    CONSTRAINT ck_elec_autonomia CHECK (autonomia_km BETWEEN 20 AND 120),
    CONSTRAINT ck_elec_potencia CHECK (potencia_watts BETWEEN 250 AND 1000)
);

--SECCION FOREIGN KEYS

ALTER TABLE bicicleta
    ADD CONSTRAINT fk_bicicleta_tipo
        FOREIGN KEY (id_tipo) REFERENCES tipo_bicicleta (id_tipo),
    ADD CONSTRAINT fk_bicicleta_cliente
        FOREIGN KEY (rut_cliente) REFERENCES cliente (rut);

ALTER TABLE bicicleta_convencional
    ADD CONSTRAINT fk_conv_bicicleta
        FOREIGN KEY (id_bicicleta) REFERENCES bicicleta (id_bicicleta)
            ON DELETE CASCADE;

ALTER TABLE bicicleta_electrica
    ADD CONSTRAINT fk_elec_bicicleta
        FOREIGN KEY (id_bicicleta) REFERENCES bicicleta (id_bicicleta)
            ON DELETE CASCADE;

-- =====================================================================
-- Datos iniciales de catálogo y registros ficticios de prueba
-- =====================================================================

INSERT INTO tipo_bicicleta (id_tipo, descripcion)
VALUES (1, 'Convencional');
INSERT INTO tipo_bicicleta (id_tipo, descripcion)
VALUES (2, 'Eléctrica');

INSERT INTO cliente (rut, nombre, telefono, correo)
VALUES ('18456789-2', 'Camila Soto', '987654321', 'camila.soto@ejemplo.cl'),
       ('19234567-K', 'Matías Rojas', '912345678', 'matias.rojas@ejemplo.cl');

INSERT INTO bicicleta (codigo, id_tipo, rut_cliente, marca, dias_arriendo, estado)
VALUES ('BIC-1001', 1, '18456789-2', 'Trek', 3, 'RESERVADA'),
       ('BIC-2045', 2, '19234567-K', 'Specialized', 2, 'EN_USO');

INSERT INTO bicicleta_convencional (id_bicicleta, tipo_terreno, cantidad_cambios)
VALUES (1, 'MONTANA', 21);

INSERT INTO bicicleta_electrica (id_bicicleta, autonomia_km, potencia_watts)
VALUES (2, 80, 500);