-- Casa de Música Armonía | MySQL 8 | usar para conexión MYSQL_LOCAL.
-- ATENCIÓN: el script elimina la base de datos anterior para reiniciar el ejercicio.
DROP DATABASE IF EXISTS armonia;
CREATE DATABASE armonia CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE armonia;

-- Catálogo de tipos: no necesitas hacer JOIN en el ejercicio.
CREATE TABLE tipo_instrumento (
    id_tipo INT NOT NULL,
    descripcion VARCHAR(20) NOT NULL,
    CONSTRAINT pk_tipo_instrumento PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_instrumento_descripcion UNIQUE (descripcion)
);

-- Datos comunes y específicos, igual que en el esquema de referencia.
CREATE TABLE productos (
    id INT NOT NULL AUTO_INCREMENT,
    id_tipo INT NOT NULL,
    nombre VARCHAR(50) NOT NULL,
    antiguedad INT NOT NULL,
    peso DECIMAL(5,2) NOT NULL,
    marca VARCHAR(50) NULL,
    afinada BOOLEAN NULL,
    disponible_prestamo BOOLEAN NULL,
    incluye_soporte BOOLEAN NULL,
    CONSTRAINT pk_instrumento PRIMARY KEY (id),
    CONSTRAINT fk_instrumento_tipo FOREIGN KEY (id_tipo)
        REFERENCES tipo_instrumento (id_tipo),
    CONSTRAINT ck_instrumento_antiguedad CHECK (antiguedad BETWEEN 0 AND 30),
    CONSTRAINT ck_instrumento_peso CHECK (peso > 0)
);

INSERT INTO tipo_instrumento (id_tipo, descripcion) VALUES (1, 'Guitarra');
INSERT INTO tipo_instrumento (id_tipo, descripcion) VALUES (2, 'Teclado');
