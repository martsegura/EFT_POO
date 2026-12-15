-- =====================================================================
-- TCG Vault - Base de datos (MySQL 8)
-- Esquema normalizado a tercera forma normal (5 tablas):
--   coleccionista, carta, carta_pokemon, carta_magic y carta_mitos.
-- La tabla carta guarda solo los datos comunes. Los datos propios de
-- cada juego viven en su propia tabla, relacionada 1:1 con carta.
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
-- Datos comunes de todas las cartas.
-- No contiene columnas propias de Pokémon, Magic ni Mitos y Leyendas.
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
    CONSTRAINT pk_carta PRIMARY KEY (id),
    CONSTRAINT uq_carta_codigo UNIQUE (codigo),
    CONSTRAINT fk_carta_coleccionista FOREIGN KEY (coleccionista_id)
        REFERENCES coleccionista (id) ON DELETE RESTRICT,
    CONSTRAINT ck_carta_nombre CHECK (CHAR_LENGTH(nombre) BETWEEN 2 AND 80),
    CONSTRAINT ck_carta_juego CHECK (juego IN ('PKM', 'MTG', 'MYL')),
    CONSTRAINT ck_carta_codigo_juego CHECK (
        (juego = 'PKM' AND codigo LIKE 'PKM-%')
        OR (juego = 'MTG' AND codigo LIKE 'MTG-%')
        OR (juego = 'MYL' AND codigo LIKE 'MYL-%')
    ),
    CONSTRAINT ck_carta_rareza CHECK (rareza IN ('Común', 'Poco común', 'Rara', 'Ultra rara', 'Secreta')),
    CONSTRAINT ck_carta_condicion CHECK (condicion IN ('Mint', 'Near Mint', 'Excelente', 'Buena', 'Jugada')),
    CONSTRAINT ck_carta_precio CHECK (precio_base BETWEEN 1000 AND 10000000),
    CONSTRAINT ck_carta_estado CHECK (estado IN ('RECIBIDA', 'EN_VITRINA', 'VENDIDA'))
);

-- ---------------------------------------------------------------------
-- Datos propios de las cartas Pokémon (una fila por carta Pokémon).
-- ---------------------------------------------------------------------
CREATE TABLE carta_pokemon (
    carta_id       INT         NOT NULL,
    tipo_pokemon   VARCHAR(20) NOT NULL,
    etapa_pokemon  VARCHAR(12) NOT NULL,
    CONSTRAINT pk_carta_pokemon PRIMARY KEY (carta_id),
    CONSTRAINT fk_carta_pokemon_carta FOREIGN KEY (carta_id)
        REFERENCES carta (id) ON DELETE CASCADE,
    CONSTRAINT ck_carta_pokemon_tipo CHECK (tipo_pokemon IN (
        'Fuego', 'Agua', 'Planta', 'Eléctrico', 'Psíquico',
        'Lucha', 'Oscuro', 'Metal', 'Dragón', 'Incoloro'
    )),
    CONSTRAINT ck_carta_pokemon_etapa CHECK (etapa_pokemon IN ('Básica', 'Evolución'))
);

-- ---------------------------------------------------------------------
-- Datos propios de las cartas Magic (una fila por carta Magic).
-- ---------------------------------------------------------------------
CREATE TABLE carta_magic (
    carta_id      INT         NOT NULL,
    color_magic   VARCHAR(12) NOT NULL,
    tipo_magic    VARCHAR(20) NOT NULL,
    CONSTRAINT pk_carta_magic PRIMARY KEY (carta_id),
    CONSTRAINT fk_carta_magic_carta FOREIGN KEY (carta_id)
        REFERENCES carta (id) ON DELETE CASCADE,
    CONSTRAINT ck_carta_magic_color CHECK (color_magic IN (
        'Blanco', 'Azul', 'Negro', 'Rojo', 'Verde', 'Incoloro'
    )),
    CONSTRAINT ck_carta_magic_tipo CHECK (tipo_magic IN (
        'Criatura', 'Instantáneo', 'Conjuro', 'Encantamiento', 'Artefacto', 'Tierra'
    ))
);

-- ---------------------------------------------------------------------
-- Datos propios de las cartas de Mitos y Leyendas (una fila por carta).
-- ---------------------------------------------------------------------
CREATE TABLE carta_mitos (
    carta_id      INT         NOT NULL,
    raza_mitos    VARCHAR(12) NOT NULL,
    tipo_mitos    VARCHAR(12) NOT NULL,
    CONSTRAINT pk_carta_mitos PRIMARY KEY (carta_id),
    CONSTRAINT fk_carta_mitos_carta FOREIGN KEY (carta_id)
        REFERENCES carta (id) ON DELETE CASCADE,
    CONSTRAINT ck_carta_mitos_raza CHECK (raza_mitos IN (
        'Humano', 'Elfo', 'Orco', 'Dragón', 'Bestia', 'Otro'
    )),
    CONSTRAINT ck_carta_mitos_tipo CHECK (tipo_mitos IN (
        'Aliado', 'Tótem', 'Talismán', 'Arma'
    ))
);

-- ---------------------------------------------------------------------
-- Datos ficticios para la demostración.
-- Camila tiene 3 cartas (límite R2), Matías 2 y Fernanda 1.
-- Total de cartas: 6. Suma de precios calculados: $168.350.
-- ---------------------------------------------------------------------
INSERT INTO coleccionista (id, rut, nombre, telefono, correo) VALUES
    (1, '12.345.678-9', 'Camila Rojas',   '912345678', 'camila.rojas@correo.cl'),
    (2, '9.876.543-2',  'Matías Herrera', '923456789', 'matias.herrera@correo.cl'),
    (3, '15.432.109-8', 'Fernanda Soto',  '934567890', 'fernanda.soto@correo.cl');

INSERT INTO carta (id, codigo, nombre, juego, rareza, condicion, precio_base,
                   fecha_ingreso, estado, coleccionista_id) VALUES
    (1, 'PKM-0001', 'Dragón de Ceniza',      'PKM', 'Ultra rara', 'Near Mint', 45000, '2025-05-12', 'RECIBIDA',   1),
    (2, 'PKM-0002', 'Semilla Solar',         'PKM', 'Rara',       'Excelente', 12000, '2025-05-18', 'EN_VITRINA', 1),
    (3, 'MTG-0001', 'Guardián del Alba',     'MTG', 'Rara',       'Near Mint', 30000, '2025-06-02', 'EN_VITRINA', 1),
    (4, 'MTG-0002', 'Ritual de Sombras',     'MTG', 'Poco común', 'Buena',      8000, '2025-06-09', 'RECIBIDA',   2),
    (5, 'MYL-0001', 'Wyrm de la Cordillera', 'MYL', 'Ultra rara', 'Excelente', 22000, '2025-06-15', 'RECIBIDA',   2),
    (6, 'MYL-0002', 'Tótem del Valle',       'MYL', 'Común',      'Buena',      4000, '2025-06-21', 'VENDIDA',    3);

INSERT INTO carta_pokemon (carta_id, tipo_pokemon, etapa_pokemon) VALUES
    (1, 'Dragón', 'Evolución'),
    (2, 'Planta', 'Básica');

INSERT INTO carta_magic (carta_id, color_magic, tipo_magic) VALUES
    (3, 'Blanco', 'Criatura'),
    (4, 'Negro', 'Conjuro');

INSERT INTO carta_mitos (carta_id, raza_mitos, tipo_mitos) VALUES
    (5, 'Dragón', 'Aliado'),
    (6, 'Humano', 'Tótem');
