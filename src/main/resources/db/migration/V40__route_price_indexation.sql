-- Year up to which the prices of a route have been adjusted for inflation.
-- Routes created before this migration are considered indexed up to their creation year.
ALTER TABLE route.route ADD COLUMN prices_indexed_year INTEGER;
UPDATE route.route SET prices_indexed_year = EXTRACT(YEAR FROM created_at)::INTEGER;
ALTER TABLE route.route ALTER COLUMN prices_indexed_year SET NOT NULL;

CREATE INDEX idx_route_prices_indexed_year ON route.route (prices_indexed_year, id);
