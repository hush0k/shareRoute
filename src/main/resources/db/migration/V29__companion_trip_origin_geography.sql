-- Generated from origin_lat/origin_lng, so it can never drift from them; used only for "trips near me" search.
ALTER TABLE companion.trip
    ADD COLUMN origin geography(Point, 4326)
        GENERATED ALWAYS AS (ST_SetSRID(ST_MakePoint(origin_lng, origin_lat), 4326)::geography) STORED;

CREATE INDEX idx_companion_trip_origin ON companion.trip USING GIST (origin) WHERE status = 'OPEN';
