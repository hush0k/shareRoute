-- Idempotent creation for offline clients: the same (user, client_id) never creates two rows.
ALTER TABLE post.post       ADD COLUMN client_id UUID;
ALTER TABLE route.route     ADD COLUMN client_id UUID;
ALTER TABLE comment.comment ADD COLUMN client_id UUID;

CREATE UNIQUE INDEX uq_post_user_client    ON post.post       (user_id, client_id) WHERE client_id IS NOT NULL;
CREATE UNIQUE INDEX uq_route_user_client   ON route.route     (user_id, client_id) WHERE client_id IS NOT NULL;
CREATE UNIQUE INDEX uq_comment_user_client ON comment.comment (user_id, client_id) WHERE client_id IS NOT NULL;

-- "Changed since" lookups of the sync endpoint.
CREATE INDEX idx_post_user_updated    ON post.post       (user_id, updated_at);
CREATE INDEX idx_route_user_updated   ON route.route     (user_id, updated_at);
CREATE INDEX idx_comment_user_updated ON comment.comment (user_id, updated_at);

-- Tombstones of deleted posts, routes and comments.
CREATE SCHEMA IF NOT EXISTS sync;

CREATE TABLE sync.deletion (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_id    UUID        NOT NULL,
    entity_type TEXT        NOT NULL CHECK (entity_type IN ('POST', 'ROUTE', 'COMMENT')),
    entity_id   UUID        NOT NULL,
    deleted_at  TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_deletion_owner_deleted ON sync.deletion (owner_id, deleted_at);
