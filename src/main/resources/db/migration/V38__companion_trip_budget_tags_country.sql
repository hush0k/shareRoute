-- Trip: country (no FK, it lives in the geography schema), budget per person in tenge, tags for filtering.
ALTER TABLE companion.trip
    ADD COLUMN country_id        UUID,
    ADD COLUMN budget_per_person INT,
    ADD CONSTRAINT ck_trip_budget CHECK (budget_per_person IS NULL OR budget_per_person >= 0);

CREATE INDEX idx_companion_trip_country ON companion.trip (country_id) WHERE status = 'OPEN';

CREATE TABLE companion.trip_tag (
    trip_id UUID        NOT NULL REFERENCES companion.trip (id) ON DELETE CASCADE,
    tag     VARCHAR(32) NOT NULL,
    PRIMARY KEY (trip_id, tag)
);

CREATE INDEX idx_companion_trip_tag_tag ON companion.trip_tag (tag);
