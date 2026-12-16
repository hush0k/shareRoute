-- Trip: explicit end date (instead of duration), number of people and transport type.
ALTER TABLE companion.trip
    ADD COLUMN end_date       DATE,
    ADD COLUMN people_count   INT NOT NULL DEFAULT 1,
    ADD COLUMN transport_type VARCHAR(32);

UPDATE companion.trip SET end_date = start_date + (duration_days - 1);

ALTER TABLE companion.trip
    ALTER COLUMN end_date SET NOT NULL,
    DROP COLUMN duration_days,
    ADD CONSTRAINT ck_trip_dates CHECK (end_date >= start_date),
    ADD CONSTRAINT ck_trip_people_count CHECK (people_count BETWEEN 1 AND 100);

-- Join request: the trip author accepts or rejects it, the requester sees the outcome.
ALTER TABLE companion.join_request
    ADD COLUMN status     VARCHAR(16) NOT NULL DEFAULT 'PENDING',
    ADD COLUMN decided_at TIMESTAMPTZ,
    ADD CONSTRAINT ck_join_request_status CHECK (status IN ('PENDING', 'ACCEPTED', 'REJECTED'));

CREATE INDEX idx_join_request_requester ON companion.join_request (requester_id, created_at DESC);
