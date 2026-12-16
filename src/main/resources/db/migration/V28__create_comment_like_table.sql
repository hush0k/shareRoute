CREATE TABLE comment.comment_like (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    comment_id UUID        NOT NULL,
    user_id    UUID        NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT uq_comment_like_comment_user UNIQUE (comment_id, user_id),
    CONSTRAINT fk_comment_like_comment
        FOREIGN KEY (comment_id) REFERENCES comment.comment (id) ON DELETE CASCADE
);

CREATE INDEX idx_comment_like_user_id ON comment.comment_like (user_id);
