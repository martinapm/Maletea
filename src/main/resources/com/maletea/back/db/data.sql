-- Datos iniciales: categorías y elementos predeterminados.
-- Se ejecuta UNA SOLA VEZ, justo después de crear la base de datos (no es idempotente).
-- Son las reglas de ejemplo de DemoRuleService; las cantidades son provisionales.
--
-- La cuenta de administrador NO se crea aquí, para no dejar una contraseña en el repositorio.

INSERT INTO categories (id, name, position) VALUES
    (1, 'Ropa',          1),
    (2, 'Aseo',          2),
    (3, 'Documentación', 3),
    (4, 'Electrónica',   4),
    (5, 'Botiquín',      5);

INSERT INTO item_rules (id, name, category_id, mode, amount, position) VALUES
    ( 1, 'Camisetas',           1, 'PER_DAY',    1,  1),
    ( 2, 'Ropa interior',       1, 'PER_DAY',    1,  2),
    ( 3, 'Calcetines',          1, 'PER_DAY',    1,  3),
    ( 4, 'Pantalones',          1, 'PER_PERSON', 2,  4),
    ( 5, 'Bañador',             1, 'PER_PERSON', 2,  5),
    ( 6, 'Chanclas',            1, 'PER_PERSON', 1,  6),
    ( 7, 'Toalla de playa',     1, 'PER_PERSON', 1,  7),
    ( 8, 'Calzado cómodo',      1, 'PER_PERSON', 1,  8),
    ( 9, 'Botas de montaña',    1, 'PER_PERSON', 1,  9),
    (10, 'Chubasquero',         1, 'PER_PERSON', 1, 10),
    (11, 'Abrigo',              1, 'PER_PERSON', 1, 11),
    (12, 'Gorro y guantes',     1, 'PER_PERSON', 1, 12),
    (13, 'Cepillo de dientes',  2, 'PER_PERSON', 1, 13),
    (14, 'Pasta de dientes',    2, 'PER_TRIP',   1, 14),
    (15, 'Desodorante',         2, 'PER_PERSON', 1, 15),
    -- Dos reglas para el mismo elemento: a la playa siempre, y a los demás sitios solo en verano.
    (16, 'Protector solar',     2, 'PER_TRIP',   1, 16),
    (17, 'Protector solar',     2, 'PER_TRIP',   1, 17),
    (18, 'DNI o pasaporte',     3, 'PER_PERSON', 1, 18),
    (19, 'Tarjeta sanitaria',   3, 'PER_PERSON', 1, 19),
    (20, 'Billetes y reservas', 3, 'PER_TRIP',   1, 20),
    (21, 'Cargador del móvil',  4, 'PER_PERSON', 1, 21),
    (22, 'Batería externa',     4, 'PER_TRIP',   1, 22),
    (23, 'Medicación habitual', 5, 'PER_PERSON', 1, 23),
    (24, 'Tiritas',             5, 'PER_TRIP',   1, 24);

-- Tipos de viaje: todos, salvo las reglas que solo van a ciertos sitios.
INSERT INTO rule_trip_types (rule_id, trip_type)
SELECT r.id, t.column1
FROM item_rules r, (VALUES ('BEACH'), ('CITY'), ('MOUNTAIN')) t
WHERE r.id NOT IN (5, 6, 7, 8, 9, 10, 16, 17);

INSERT INTO rule_trip_types (rule_id, trip_type) VALUES
    ( 5, 'BEACH'), ( 6, 'BEACH'), ( 7, 'BEACH'),
    ( 8, 'CITY'),
    ( 9, 'MOUNTAIN'), (10, 'MOUNTAIN'),
    (16, 'BEACH'),
    (17, 'CITY'), (17, 'MOUNTAIN');

-- Épocas: todas, salvo las reglas que solo van en invierno o en verano.
INSERT INTO rule_seasons (rule_id, season)
SELECT r.id, s.column1
FROM item_rules r, (VALUES ('SPRING'), ('SUMMER'), ('AUTUMN'), ('WINTER')) s
WHERE r.id NOT IN (11, 12, 17);

INSERT INTO rule_seasons (rule_id, season) VALUES
    (11, 'WINTER'), (12, 'WINTER'),
    (17, 'SUMMER');
