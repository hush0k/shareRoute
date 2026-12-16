-- Posts and routes can be saved as drafts (visible only to their author) before being published.
ALTER TABLE post.post
    ADD COLUMN status TEXT NOT NULL DEFAULT 'PUBLISHED',
    ADD CONSTRAINT ck_post_status CHECK (status IN ('PUBLISHED', 'DRAFTED'));

ALTER TABLE route.route
    ADD COLUMN status TEXT NOT NULL DEFAULT 'PUBLISHED',
    ADD CONSTRAINT ck_route_status CHECK (status IN ('PUBLISHED', 'DRAFTED'));

CREATE INDEX idx_post_user_id_status ON post.post (user_id, status);
CREATE INDEX idx_route_user_id_status ON route.route (user_id, status);
