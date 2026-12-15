-- Route media now stores image URLs directly (files live in Cloudflare R2, see the media module)
-- instead of a reference to a not-yet-existing media entity. Old rows pointed to nothing.
DELETE FROM route.route_media;

ALTER TABLE route.route_media
    DROP COLUMN media_id,
    ADD COLUMN full_url  TEXT NOT NULL,
    ADD COLUMN thumb_url TEXT NOT NULL;
