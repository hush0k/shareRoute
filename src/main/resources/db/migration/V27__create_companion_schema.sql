CREATE SCHEMA IF NOT EXISTS companion;

-- user_id / requester_id / trip_owner_id intentionally have no FK: they live in another schema
-- (modules may be split into services later).
CREATE TABLE companion.trip (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id       UUID             NOT NULL,
    origin_lat    DOUBLE PRECISION NOT NULL,
    origin_lng    DOUBLE PRECISION NOT NULL,
    origin_name   VARCHAR(255),
    destination   VARCHAR(255)     NOT NULL,
    start_date    DATE             NOT NULL,
    duration_days INT              NOT NULL CHECK (duration_days BETWEEN 1 AND 365),
    description   VARCHAR(2000),
    status        VARCHAR(16)      NOT NULL DEFAULT 'OPEN',
    created_at    TIMESTAMPTZ      NOT NULL,
    updated_at    TIMESTAMPTZ      NOT NULL,
    closed_at     TIMESTAMPTZ
);

CREATE INDEX idx_companion_trip_open ON companion.trip (start_date) WHERE status = 'OPEN';
CREATE INDEX idx_companion_trip_user ON companion.trip (user_id, created_at DESC);

CREATE TABLE companion.join_request (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    trip_id       UUID         NOT NULL,
    trip_owner_id UUID         NOT NULL,
    requester_id  UUID         NOT NULL,
    contact       VARCHAR(255) NOT NULL,
    message       VARCHAR(1000),
    seen          BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at    TIMESTAMPTZ  NOT NULL,

    CONSTRAINT fk_join_request_trip FOREIGN KEY (trip_id) REFERENCES companion.trip (id) ON DELETE CASCADE,
    CONSTRAINT uq_join_request_trip_requester UNIQUE (trip_id, requester_id)
);

CREATE INDEX idx_join_request_trip ON companion.join_request (trip_id, created_at);
CREATE INDEX idx_join_request_owner ON companion.join_request (trip_owner_id, created_at DESC);
CREATE INDEX idx_join_request_owner_unseen ON companion.join_request (trip_owner_id) WHERE seen = FALSE;
