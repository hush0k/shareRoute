-- Trip: several transport types, who may join, optional linked route and a draft plan.
ALTER TABLE companion.trip
    ADD COLUMN join_policy VARCHAR(16) NOT NULL DEFAULT 'ALL',
    ADD COLUMN route_id    UUID,
    ADD CONSTRAINT ck_trip_join_policy CHECK (join_policy IN ('ALL', 'FRIENDS', 'FOLLOWERS'));

CREATE TABLE companion.trip_transport (
    trip_id        UUID        NOT NULL REFERENCES companion.trip (id) ON DELETE CASCADE,
    transport_type VARCHAR(32) NOT NULL,
    PRIMARY KEY (trip_id, transport_type)
);

INSERT INTO companion.trip_transport (trip_id, transport_type)
SELECT id, transport_type FROM companion.trip WHERE transport_type IS NOT NULL;

CREATE TABLE companion.trip_plan_step (
    trip_id    UUID         NOT NULL REFERENCES companion.trip (id) ON DELETE CASCADE,
    step_order INT          NOT NULL,
    title      VARCHAR(255) NOT NULL,
    PRIMARY KEY (trip_id, step_order)
);
