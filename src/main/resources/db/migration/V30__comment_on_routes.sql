-- Comments can now target a route as well as a post: exactly one of post_id / route_id is set.
-- route_id has no FK (route lives in another schema; modules may be split later).
ALTER TABLE comment.comment ALTER COLUMN post_id DROP NOT NULL;
ALTER TABLE comment.comment ADD COLUMN route_id UUID;
ALTER TABLE comment.comment ADD CONSTRAINT ck_comment_single_target CHECK ((post_id IS NULL) <> (route_id IS NULL));

CREATE INDEX idx_comment_route_top ON comment.comment (route_id, created_at DESC) WHERE parent_id IS NULL;
