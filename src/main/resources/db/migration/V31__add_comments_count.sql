-- Denormalized comment counters (replies included), kept up to date by CommentCountChangedEvent listeners.
ALTER TABLE post.post   ADD COLUMN comments_count BIGINT NOT NULL DEFAULT 0;
ALTER TABLE route.route ADD COLUMN comments_count BIGINT NOT NULL DEFAULT 0;

UPDATE post.post p
SET comments_count = (SELECT count(*) FROM comment.comment c WHERE c.post_id = p.id);

UPDATE route.route r
SET comments_count = (SELECT count(*) FROM comment.comment c WHERE c.route_id = r.id);
