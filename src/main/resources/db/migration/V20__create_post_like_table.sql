CREATE TABLE post.post_like (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    post_id    UUID        NOT NULL,
    user_id    UUID        NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT uq_post_like_post_user UNIQUE (post_id, user_id),
    CONSTRAINT fk_post_like_post
        FOREIGN KEY (post_id) REFERENCES post.post (id) ON DELETE CASCADE
);

CREATE INDEX idx_post_like_user_id ON post.post_like (user_id);
