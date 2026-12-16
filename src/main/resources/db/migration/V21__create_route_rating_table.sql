CREATE TABLE route.route_rating (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    route_id   UUID        NOT NULL,
    user_id    UUID        NOT NULL,
    rating     INTEGER     NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT uq_route_rating_route_user UNIQUE (route_id, user_id),
    CONSTRAINT ck_route_rating_range CHECK (rating BETWEEN 1 AND 5),
    CONSTRAINT fk_route_rating_route
        FOREIGN KEY (route_id) REFERENCES route.route (id) ON DELETE CASCADE
);

CREATE INDEX idx_route_rating_user_id ON route.route_rating (user_id);
