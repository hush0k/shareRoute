CREATE SCHEMA IF NOT EXISTS comment;

-- post_id / user_id intentionally have no FK: they live in other schemas (modules may be split later).
-- Replies are one level deep: parent_id always points to a top-level comment.
CREATE TABLE comment.comment (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    post_id    UUID         NOT NULL,
    user_id    UUID         NOT NULL,
    parent_id  UUID,
    content    VARCHAR(2000) NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL,
    updated_at TIMESTAMPTZ  NOT NULL,

    CONSTRAINT fk_comment_parent
        FOREIGN KEY (parent_id) REFERENCES comment.comment (id) ON DELETE CASCADE
);

CREATE INDEX idx_comment_post_top ON comment.comment (post_id, created_at DESC) WHERE parent_id IS NULL;
CREATE INDEX idx_comment_parent ON comment.comment (parent_id, created_at);
CREATE INDEX idx_comment_user_id ON comment.comment (user_id);
