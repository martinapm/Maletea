-- Esquema de la base de datos de Maletea (SQLite).
--
-- Se puede ejecutar en cada arranque: solo crea lo que falta.
-- SQLite no aplica las claves ajenas por defecto: cada conexión tiene que ejecutar
-- PRAGMA foreign_keys = ON; al abrirse, o los ON DELETE CASCADE no harán nada.
--
-- Los enums de Java (Role, TripType, Season, QuantityMode) se guardan con su name().
-- Las fechas se guardan como texto ISO-8601 (yyyy-MM-dd), que es lo que da LocalDate.toString().

PRAGMA user_version = 1;

-- Cuentas. El correo identifica la cuenta y no distingue mayúsculas.
-- La contraseña se guarda solo como hash BCrypt, nunca en claro.
CREATE TABLE IF NOT EXISTS users (
    id            INTEGER PRIMARY KEY,
    name          TEXT    NOT NULL,
    email         TEXT    NOT NULL UNIQUE COLLATE NOCASE,
    password_hash TEXT    NOT NULL,
    role          TEXT    NOT NULL DEFAULT 'USER' CHECK (role IN ('USER', 'ADMIN')),
    active        INTEGER NOT NULL DEFAULT 1 CHECK (active IN (0, 1))
);

-- Categorías de la lista, en el orden en que se muestran.
CREATE TABLE IF NOT EXISTS categories (
    id       INTEGER PRIMARY KEY,
    name     TEXT    NOT NULL UNIQUE,
    position INTEGER NOT NULL
);

-- Elementos predeterminados (ItemRule). Puede haber varias reglas con el mismo nombre
-- (p. ej. "Protector solar" para playa y para verano), así que el nombre no es único.
-- Se enlazan con la categoría por id: renombrar una categoría no toca las reglas,
-- y no se puede borrar una categoría que aún tiene reglas (RESTRICT).
CREATE TABLE IF NOT EXISTS item_rules (
    id          INTEGER PRIMARY KEY,
    name        TEXT    NOT NULL,
    category_id INTEGER NOT NULL REFERENCES categories (id) ON DELETE RESTRICT,
    mode        TEXT    NOT NULL CHECK (mode IN ('PER_TRIP', 'PER_PERSON', 'PER_DAY')),
    amount      INTEGER NOT NULL CHECK (amount > 0),
    position    INTEGER NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_item_rules_category ON item_rules (category_id);

-- Tipos de viaje y épocas en las que se aplica cada regla (los Set<> de ItemRule).
CREATE TABLE IF NOT EXISTS rule_trip_types (
    rule_id   INTEGER NOT NULL REFERENCES item_rules (id) ON DELETE CASCADE,
    trip_type TEXT    NOT NULL CHECK (trip_type IN ('BEACH', 'CITY', 'MOUNTAIN')),
    PRIMARY KEY (rule_id, trip_type)
);

CREATE TABLE IF NOT EXISTS rule_seasons (
    rule_id INTEGER NOT NULL REFERENCES item_rules (id) ON DELETE CASCADE,
    season  TEXT    NOT NULL CHECK (season IN ('SPRING', 'SUMMER', 'AUTUMN', 'WINTER')),
    PRIMARY KEY (rule_id, season)
);

-- Viajes de cada usuario. Al borrar la cuenta se borran sus viajes.
-- La época se guarda aunque se pueda calcular con Season.of(departure),
-- porque Trip la recibe aparte y así se respeta lo que se eligió al crearlo.
CREATE TABLE IF NOT EXISTS trips (
    id          INTEGER PRIMARY KEY,
    user_id     INTEGER NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    destination TEXT    NOT NULL,
    departure   TEXT    NOT NULL CHECK (date(departure) IS departure), -- IS y no =: con = un NULL pasaría el CHECK
    days        INTEGER NOT NULL CHECK (days > 0),
    people      INTEGER NOT NULL CHECK (people > 0),
    trip_type   TEXT    NOT NULL CHECK (trip_type IN ('BEACH', 'CITY', 'MOUNTAIN')),
    season      TEXT    NOT NULL CHECK (season IN ('SPRING', 'SUMMER', 'AUTUMN', 'WINTER'))
);

CREATE INDEX IF NOT EXISTS idx_trips_user ON trips (user_id);

-- Lista de equipaje de cada viaje, en su orden.
-- La categoría se copia como texto y no como clave ajena: la lista de un viaje
-- no cambia si luego el administrador renombra o borra la categoría.
CREATE TABLE IF NOT EXISTS trip_items (
    id       INTEGER PRIMARY KEY,
    trip_id  INTEGER NOT NULL REFERENCES trips (id) ON DELETE CASCADE,
    position INTEGER NOT NULL,
    name     TEXT    NOT NULL,
    category TEXT    NOT NULL,
    quantity INTEGER NOT NULL CHECK (quantity >= 0),
    packed   INTEGER NOT NULL DEFAULT 0 CHECK (packed IN (0, 1))
);

CREATE INDEX IF NOT EXISTS idx_trip_items_trip ON trip_items (trip_id, position);

-- Plantillas de cada usuario. Al borrar la cuenta se borran sus plantillas.
CREATE TABLE IF NOT EXISTS templates (
    id        INTEGER PRIMARY KEY,
    user_id   INTEGER NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    name      TEXT    NOT NULL,
    trip_type TEXT    NOT NULL CHECK (trip_type IN ('BEACH', 'CITY', 'MOUNTAIN'))
);

CREATE INDEX IF NOT EXISTS idx_templates_user ON templates (user_id);

-- Elementos de cada plantilla. No tienen "packed": las plantillas guardan elementos sin marcar.
CREATE TABLE IF NOT EXISTS template_items (
    id          INTEGER PRIMARY KEY,
    template_id INTEGER NOT NULL REFERENCES templates (id) ON DELETE CASCADE,
    position    INTEGER NOT NULL,
    name        TEXT    NOT NULL,
    category    TEXT    NOT NULL,
    quantity    INTEGER NOT NULL CHECK (quantity >= 0)
);

CREATE INDEX IF NOT EXISTS idx_template_items_template ON template_items (template_id, position);
