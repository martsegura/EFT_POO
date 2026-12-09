-- =====================================================================
-- TCG Vault - Base de datos (MySQL 8)
-- Crea la base de datos tcgvault, sus dos tablas y los datos de prueba.
-- Ejecuta el script completo desde MySQL Workbench o la consola.
-- =====================================================================

-- ATENCIÓN: este script elimina la base tcgvault si ya existe.
DROP DATABASE IF EXISTS tcgvault;
CREATE DATABASE tcgvault CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE tcgvault;

-- ---------------------------------------------------------------------
-- Coleccionistas que entregan cartas en consignación.
-- ---------------------------------------------------------------------
CREATE TABLE coleccionista (
    id        INT          NOT NULL AUTO_INCREMENT,
    rut       VARCHAR(12)  NOT NULL,
    nombre    VARCHAR(60)  NOT NULL,
    telefono  VARCHAR(9)   NOT NULL,
    correo    VARCHAR(80)  NULL,
    CONSTRAINT pk_coleccionista PRIMARY KEY (id),
    CONSTRAINT uq_coleccionista_rut UNIQUE (rut),
    CONSTRAINT ck_coleccionista_nombre CHECK (CHAR_LENGTH(nombre) BETWEEN 3 AND 60),
    CONSTRAINT ck_coleccionista_telefono CHECK (CHAR_LENGTH(telefono) = 9)
);

-- ---------------------------------------------------------------------
-- Cartas registradas.
-- Las columnas tipo_pokemon, etapa_pokemon, color_magic, tipo_magic,
-- raza_mitos, tipo_mitos, color_one_piece y tipo_one_piece se usan
-- según el juego y quedan en NULL en los demás casos.
-- ---------------------------------------------------------------------
CREATE TABLE carta (
    id               INT          NOT NULL AUTO_INCREMENT,
    codigo           VARCHAR(8)   NOT NULL,
    nombre           VARCHAR(80)  NOT NULL,
    juego            VARCHAR(3)   NOT NULL,
    rareza           VARCHAR(20)  NOT NULL,
    condicion        VARCHAR(20)  NOT NULL,
    precio_base      INT          NOT NULL,
    fecha_ingreso    DATE         NOT NULL,
    estado           VARCHAR(12)  NOT NULL,
    coleccionista_id INT          NOT NULL,
    tipo_pokemon     VARCHAR(20)  NULL,
    etapa_pokemon    VARCHAR(12)  NULL,
    color_magic      VARCHAR(12)  NULL,
    tipo_magic       VARCHAR(20)  NULL,
    raza_mitos       VARCHAR(12)  NULL,
    tipo_mitos       VARCHAR(12)  NULL,
    color_one_piece  VARCHAR(12)  NULL,
    tipo_one_piece   VARCHAR(12)  NULL,
    CONSTRAINT pk_carta PRIMARY KEY (id),
    CONSTRAINT uq_carta_codigo UNIQUE (codigo),
    CONSTRAINT fk_carta_coleccionista FOREIGN KEY (coleccionista_id)
        REFERENCES coleccionista (id) ON DELETE RESTRICT,
    CONSTRAINT ck_carta_nombre CHECK (CHAR_LENGTH(nombre) BETWEEN 2 AND 80),
    CONSTRAINT ck_carta_juego CHECK (juego IN ('PKM', 'MTG', 'MYL', 'OPC')),
    CONSTRAINT ck_carta_rareza CHECK (rareza IN ('Común', 'Poco común', 'Rara', 'Ultra rara', 'Secreta')),
    CONSTRAINT ck_carta_condicion CHECK (condicion IN ('Mint', 'Near Mint', 'Excelente', 'Buena', 'Jugada')),
    CONSTRAINT ck_carta_precio CHECK (precio_base BETWEEN 1000 AND 10000000),
    CONSTRAINT ck_carta_estado CHECK (estado IN ('RECIBIDA', 'EN_VITRINA', 'VENDIDA'))
);

-- ---------------------------------------------------------------------
-- Datos ficticios para la demostración.
-- ---------------------------------------------------------------------
INSERT INTO coleccionista (id, rut, nombre, telefono, correo) VALUES
    (1, '12.345.678-9', 'Camila Rojas',   '912345678', 'camila.rojas@correo.cl'),
    (2, '9.876.543-2',  'Matías Herrera', '923456789', 'matias.herrera@correo.cl'),
    (3, '15.432.109-8', 'Fernanda Soto',  '934567890', 'fernanda.soto@correo.cl'),
    (4, '18.765.432-1', 'Diego Salazar',  '945678901', 'diego.salazar@correo.cl');

INSERT INTO carta (id, codigo, nombre, juego, rareza, condicion, precio_base,
                   fecha_ingreso, estado, coleccionista_id, tipo_pokemon, etapa_pokemon,
                   color_magic, tipo_magic, raza_mitos, tipo_mitos,
                   color_one_piece, tipo_one_piece) VALUES
    (1, 'PKM-0001', 'Dragón de Ceniza',      'PKM', 'Ultra rara', 'Near Mint', 45000, '2025-05-12', 'RECIBIDA',   1, 'Dragón',  'Evolución', NULL, NULL, NULL, NULL, NULL, NULL),
    (2, 'PKM-0002', 'Semilla Solar',         'PKM', 'Rara',       'Excelente', 12000, '2025-05-18', 'EN_VITRINA', 1, 'Planta',  'Básica',    NULL, NULL, NULL, NULL, NULL, NULL),
    (3, 'MTG-0001', 'Guardián del Alba',     'MTG', 'Rara',       'Near Mint', 30000, '2025-06-02', 'EN_VITRINA', 2, NULL, NULL, 'Blanco', 'Criatura', NULL, NULL, NULL, NULL),
    (4, 'MTG-0002', 'Ritual de Sombras',     'MTG', 'Poco común', 'Buena',      8000, '2025-06-09', 'RECIBIDA',   2, NULL, NULL, 'Negro', 'Conjuro',  NULL, NULL, NULL, NULL),
    (5, 'MYL-0001', 'Wyrm de la Cordillera', 'MYL', 'Ultra rara', 'Excelente', 22000, '2025-06-15', 'RECIBIDA',   3, NULL, NULL, NULL, NULL, 'Dragón', 'Aliado', NULL, NULL),
    (6, 'MYL-0002', 'Tótem del Valle',       'MYL', 'Común',      'Buena',      4000, '2025-06-21', 'EN_VITRINA', 3, NULL, NULL, NULL, NULL, 'Humano', 'Tótem',  NULL, NULL),
    (7, 'OPC-0001', 'Capitán de la Niebla',  'OPC', 'Secreta',    'Near Mint', 60000, '2025-07-03', 'RECIBIDA',   4, NULL, NULL, NULL, NULL, NULL, NULL, 'Azul',  'Líder'),
    (8, 'OPC-0002', 'Espadachín del Mar',    'OPC', 'Rara',       'Excelente', 15000, '2025-07-10', 'VENDIDA',    4, NULL, NULL, NULL, NULL, NULL, NULL, 'Verde', 'Personaje');

