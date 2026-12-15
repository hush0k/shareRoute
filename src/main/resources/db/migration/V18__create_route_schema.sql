-- Route domain. No FK constraints to other schemas (users, geography, media):
-- *_id columns pointing outside this schema stay plain UUIDs.
CREATE EXTENSION IF NOT EXISTS postgis;

CREATE SCHEMA IF NOT EXISTS route;

CREATE TABLE route.route (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name                TEXT        NOT NULL,
    user_id             UUID        NOT NULL,
    difficulty          TEXT,
    country_id          UUID,
    city_id             UUID,
    started_at          DATE,
    ended_at            DATE,
    travelers_count     INTEGER,
    distance_kilometers NUMERIC(10, 2),
    path                geometry(LineString, 4326),
    description         TEXT,
    created_at          TIMESTAMPTZ NOT NULL,
    updated_at          TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_route_user_id_created_at ON route.route (user_id, created_at DESC);
CREATE INDEX idx_route_country_id ON route.route (country_id);
CREATE INDEX idx_route_city_id ON route.route (city_id);
CREATE INDEX idx_route_path ON route.route USING GIST (path);

CREATE TABLE route.route_media (
    id       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    route_id UUID    NOT NULL,
    media_id UUID    NOT NULL,
    position INTEGER NOT NULL,

    CONSTRAINT fk_route_media_route
        FOREIGN KEY (route_id) REFERENCES route.route (id) ON DELETE CASCADE,
    CONSTRAINT uq_route_media_route_position UNIQUE (route_id, position)
);

-- Points of route: one table per kind, all share the common columns below.
CREATE TABLE route.apartment (
    id                 UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    route_id           UUID        NOT NULL,
    name               TEXT,
    website            TEXT,
    phone_number       TEXT,
    category           TEXT        NOT NULL,
    description        TEXT,
    price              NUMERIC(12, 2),
    currency           VARCHAR(3),
    created_at         TIMESTAMPTZ NOT NULL,
    updated_at         TIMESTAMPTZ NOT NULL,
    number_of_nights   INTEGER,
    number_of_guests   INTEGER,
    meal_plan          TEXT,
    accommodation_type TEXT,

    CONSTRAINT fk_apartment_route FOREIGN KEY (route_id) REFERENCES route.route (id) ON DELETE CASCADE
);
CREATE INDEX idx_apartment_route_id ON route.apartment (route_id);

CREATE TABLE route.food (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    route_id        UUID        NOT NULL,
    name            TEXT,
    website         TEXT,
    phone_number    TEXT,
    category        TEXT        NOT NULL,
    description     TEXT,
    price           NUMERIC(12, 2),
    currency        VARCHAR(3),
    created_at      TIMESTAMPTZ NOT NULL,
    updated_at      TIMESTAMPTZ NOT NULL,
    food_place_type TEXT,
    food            TEXT,
    rating          INTEGER,

    CONSTRAINT fk_food_route FOREIGN KEY (route_id) REFERENCES route.route (id) ON DELETE CASCADE
);
CREATE INDEX idx_food_route_id ON route.food (route_id);

CREATE TABLE route.transportation (
    id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    route_id       UUID        NOT NULL,
    name           TEXT,
    website        TEXT,
    phone_number   TEXT,
    category       TEXT        NOT NULL,
    description    TEXT,
    price          NUMERIC(12, 2),
    currency       VARCHAR(3),
    created_at     TIMESTAMPTZ NOT NULL,
    updated_at     TIMESTAMPTZ NOT NULL,
    transport_type TEXT,
    fuel_type      TEXT,
    city_from_id   UUID,
    city_to_id     UUID,
    is_round_trip  BOOLEAN     NOT NULL DEFAULT FALSE,
    distance_km    INTEGER,

    CONSTRAINT fk_transportation_route FOREIGN KEY (route_id) REFERENCES route.route (id) ON DELETE CASCADE
);
CREATE INDEX idx_transportation_route_id ON route.transportation (route_id);

CREATE TABLE route.ticket (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    route_id     UUID        NOT NULL,
    name         TEXT,
    website      TEXT,
    phone_number TEXT,
    category     TEXT        NOT NULL,
    description  TEXT,
    price        NUMERIC(12, 2),
    currency     VARCHAR(3),
    created_at   TIMESTAMPTZ NOT NULL,
    updated_at   TIMESTAMPTZ NOT NULL,
    quantity     INTEGER     NOT NULL DEFAULT 1,
    total_price  NUMERIC(12, 2),

    CONSTRAINT fk_ticket_route FOREIGN KEY (route_id) REFERENCES route.route (id) ON DELETE CASCADE
);
CREATE INDEX idx_ticket_route_id ON route.ticket (route_id);

CREATE TABLE route.other (
    id                 UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    route_id           UUID        NOT NULL,
    name               TEXT,
    website            TEXT,
    phone_number       TEXT,
    category           TEXT        NOT NULL,
    description        TEXT,
    price              NUMERIC(12, 2),
    currency           VARCHAR(3),
    created_at         TIMESTAMPTZ NOT NULL,
    updated_at         TIMESTAMPTZ NOT NULL,
    other_expense_type TEXT,

    CONSTRAINT fk_other_route FOREIGN KEY (route_id) REFERENCES route.route (id) ON DELETE CASCADE
);
CREATE INDEX idx_other_route_id ON route.other (route_id);
