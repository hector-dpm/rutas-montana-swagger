-- =============================================================================
-- Script de base de datos para rutas-montana (MySQL 8)
--
-- Cómo ejecutarlo:
--   * MySQL Workbench: File > Open SQL Script > rayo (Execute).
--   * Terminal:        mysql -u root -p < rutas_db.sql
--
-- Los nombres de tabla y columnas coinciden con los de las anotaciones @Table y @Column de la
-- entidad Ruta (los nombres van explícitos en @Column(name = "...")):
--   distanciaKm -> distancia_km | desnivelPositivoM -> desnivel_positivo_m
--   duracionHoras -> duracion_horas
-- =============================================================================

-- 1) Base de datos (utf8mb4 para que las tildes y la ñ se guarden bien)
CREATE DATABASE IF NOT EXISTS rutas_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE rutas_db;

-- 2) Tabla. Si ya existe, la borramos para empezar de cero (¡se pierden los datos!).
DROP TABLE IF EXISTS rutas;

CREATE TABLE rutas (
    id                  INT           NOT NULL AUTO_INCREMENT,  -- lo genera MySQL
    nombre              VARCHAR(150)  NOT NULL,
    comunidad           VARCHAR(100)  NOT NULL,
    provincia           VARCHAR(100)  NOT NULL,
    dificultad          VARCHAR(20)   NOT NULL,
    distancia_km        DOUBLE        NOT NULL,
    desnivel_positivo_m INT           NOT NULL,
    duracion_horas      DOUBLE        NOT NULL,
    descripcion         VARCHAR(1000) NULL,
    PRIMARY KEY (id),
    -- Misma regla que @Pattern en la entidad, aplicada ahora también en la base de datos
    -- (MySQL 8.0.16 o superior; en versiones anteriores se ignora).
    CONSTRAINT chk_dificultad CHECK (dificultad IN ('FACIL', 'MODERADA', 'DIFICIL', 'MUY_DIFICIL'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- 3) Datos de ejemplo (aproximados y con fines didácticos).
-- Indicamos los ids 1 a 10; AUTO_INCREMENT continuará automáticamente en el 11.
INSERT INTO rutas
    (id, nombre, comunidad, provincia, dificultad, distancia_km, desnivel_positivo_m, duracion_horas, descripcion)
VALUES
    (1,  'Ruta del Cares', 'Asturias / Castilla y León', 'Asturias / León', 'MODERADA',
         24, 600, 7,
         'Senda excavada en la roca por la garganta del Cares, entre Poncebos y Caín, en los Picos de Europa.'),
    (2,  'Mulhacén desde la Hoya del Portillo', 'Andalucía', 'Granada', 'DIFICIL',
         21, 1300, 9,
         'Ascensión al techo de la península (3.479 m) por Sierra Nevada, con vistas hasta el Mediterráneo.'),
    (3,  'Circo de Soaso y Cola de Caballo', 'Aragón', 'Huesca', 'MODERADA',
         16, 500, 5.5,
         'Clásico del Parque Nacional de Ordesa y Monte Perdido: cascadas y paredes verticales.'),
    (4,  'Teide por Montaña Blanca', 'Canarias', 'Santa Cruz de Tenerife', 'DIFICIL',
         17, 1400, 8,
         'Subida al volcán más alto de España (3.718 m). Para la cumbre se necesita permiso.'),
    (5,  'Vega de Urriellu (Naranjo de Bulnes)', 'Asturias', 'Asturias', 'MODERADA',
         11, 750, 5,
         'Aproximación al pie del Picu Urriellu, la montaña más emblemática de los Picos de Europa.'),
    (6,  'Laguna Grande de Gredos', 'Castilla y León', 'Ávila', 'MODERADA',
         12, 400, 4.5,
         'Camino hasta el circo glaciar de Gredos, con la Laguna Grande a los pies del Almanzor.'),
    (7,  'Peñalara desde Cotos', 'Madrid', 'Madrid', 'MODERADA',
         11, 600, 5,
         'Cima del Guadarrama (2.428 m), pasando por las lagunas glaciares de Peñalara.'),
    (8,  'Estany de Sant Maurici y Aigüestortes', 'Cataluña', 'Lleida', 'MODERADA',
         14, 450, 5.5,
         'Lagos de alta montaña en el único Parque Nacional de Cataluña, con los Encantats al fondo.'),
    (9,  'Sant Jeroni (Montserrat)', 'Cataluña', 'Barcelona', 'MODERADA',
         9.5, 650, 3.5,
         'Ascenso por las agujas de conglomerado de Montserrat hasta su punto más alto (1.236 m).'),
    (10, 'Roque Nublo', 'Canarias', 'Las Palmas', 'FACIL',
         4, 250, 1.5,
         'Paseo corto hasta el monolito volcánico símbolo de Gran Canaria.');

-- 4) Comprobación rápida
SELECT id, nombre, dificultad FROM rutas ORDER BY id;
