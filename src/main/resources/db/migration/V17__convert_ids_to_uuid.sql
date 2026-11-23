-- Convert all numeric IDs (identity / serial) to UUID.
-- Existing rows are preserved: every row gets a new UUID, and all references
-- are remapped through the old numeric id. Identity sequences are dropped
-- together with the old id columns.
-- NOTE: no cross-schema FKs are added (users/post -> geography/gamefication stay plain columns).
-- first_name_group_id / last_name_group_id stay INTEGER: they are group numbers, not entity ids.

-- ---------------------------------------------------------------------------
-- 1. New UUID keys on parent tables (kept next to the old ids for remapping)
-- ---------------------------------------------------------------------------
ALTER TABLE geography.country      ADD COLUMN uuid_id UUID NOT NULL DEFAULT gen_random_uuid();
ALTER TABLE geography.city         ADD COLUMN uuid_id UUID NOT NULL DEFAULT gen_random_uuid();
ALTER TABLE gamefication.archetype ADD COLUMN uuid_id UUID NOT NULL DEFAULT gen_random_uuid();
ALTER TABLE gamefication.rank      ADD COLUMN uuid_id UUID NOT NULL DEFAULT gen_random_uuid();

-- ---------------------------------------------------------------------------
-- 2. Cross-schema reference columns (no FK constraints)
-- ---------------------------------------------------------------------------
ALTER TABLE users.users
    ADD COLUMN country_uuid UUID,
    ADD COLUMN city_uuid    UUID,
    ADD COLUMN rank_uuid    UUID;

UPDATE users.users u SET country_uuid = c.uuid_id FROM geography.country      c WHERE c.id = u.country_id;
UPDATE users.users u SET city_uuid    = c.uuid_id FROM geography.city         c WHERE c.id = u.city_id;
UPDATE users.users u SET rank_uuid    = r.uuid_id FROM gamefication.rank      r WHERE r.id = u.rank_id;

ALTER TABLE users.users
    DROP COLUMN country_id,
    DROP COLUMN city_id,
    DROP COLUMN rank_id;
ALTER TABLE users.users RENAME COLUMN country_uuid TO country_id;
ALTER TABLE users.users RENAME COLUMN city_uuid    TO city_id;
ALTER TABLE users.users RENAME COLUMN rank_uuid    TO rank_id;

ALTER TABLE post.post
    ADD COLUMN country_uuid UUID,
    ADD COLUMN city_uuid    UUID;

UPDATE post.post p SET country_uuid = c.uuid_id FROM geography.country c WHERE c.id = p.country_id;
UPDATE post.post p SET city_uuid    = c.uuid_id FROM geography.city    c WHERE c.id = p.city_id;

DROP INDEX IF EXISTS post.idx_post_city_id;
DROP INDEX IF EXISTS post.idx_post_country_id;
ALTER TABLE post.post
    DROP COLUMN country_id,
    DROP COLUMN city_id;
ALTER TABLE post.post RENAME COLUMN country_uuid TO country_id;
ALTER TABLE post.post RENAME COLUMN city_uuid    TO city_id;
CREATE INDEX idx_post_city_id    ON post.post (city_id);
CREATE INDEX idx_post_country_id ON post.post (country_id);

-- ---------------------------------------------------------------------------
-- 3. geography
-- ---------------------------------------------------------------------------
-- city_translation (child of city)
ALTER TABLE geography.city_translation
    ADD COLUMN uuid_id      UUID NOT NULL DEFAULT gen_random_uuid(),
    ADD COLUMN city_uuid    UUID;
UPDATE geography.city_translation t SET city_uuid = c.uuid_id FROM geography.city c WHERE c.id = t.city_id;
ALTER TABLE geography.city_translation ALTER COLUMN city_uuid SET NOT NULL;
ALTER TABLE geography.city_translation
    DROP CONSTRAINT fk_city_translation_city,
    DROP CONSTRAINT uq_city_translation_city_language,
    DROP COLUMN city_id,
    DROP COLUMN id;
ALTER TABLE geography.city_translation RENAME COLUMN city_uuid TO city_id;
ALTER TABLE geography.city_translation RENAME COLUMN uuid_id   TO id;

-- country_translation (child of country)
ALTER TABLE geography.country_translation
    ADD COLUMN uuid_id      UUID NOT NULL DEFAULT gen_random_uuid(),
    ADD COLUMN country_uuid UUID;
UPDATE geography.country_translation t SET country_uuid = c.uuid_id FROM geography.country c WHERE c.id = t.country_id;
ALTER TABLE geography.country_translation ALTER COLUMN country_uuid SET NOT NULL;
ALTER TABLE geography.country_translation
    DROP CONSTRAINT fk_country_translation_country,
    DROP CONSTRAINT uq_country_translation_country_language,
    DROP COLUMN country_id,
    DROP COLUMN id;
ALTER TABLE geography.country_translation RENAME COLUMN country_uuid TO country_id;
ALTER TABLE geography.country_translation RENAME COLUMN uuid_id      TO id;

-- city (child of country, parent of city_translation)
ALTER TABLE geography.city ADD COLUMN country_uuid UUID;
UPDATE geography.city ci SET country_uuid = c.uuid_id FROM geography.country c WHERE c.id = ci.country_id;
ALTER TABLE geography.city ALTER COLUMN country_uuid SET NOT NULL;
DROP INDEX geography.idx_city_country_id;
ALTER TABLE geography.city
    DROP CONSTRAINT fk_city_country,
    DROP COLUMN country_id,
    DROP COLUMN id;
ALTER TABLE geography.city RENAME COLUMN country_uuid TO country_id;
ALTER TABLE geography.city RENAME COLUMN uuid_id      TO id;

-- country
ALTER TABLE geography.country DROP COLUMN id;
ALTER TABLE geography.country RENAME COLUMN uuid_id TO id;

-- keys / defaults
ALTER TABLE geography.country ADD PRIMARY KEY (id);
ALTER TABLE geography.city    ADD PRIMARY KEY (id);
ALTER TABLE geography.country_translation ADD PRIMARY KEY (id);
ALTER TABLE geography.city_translation    ADD PRIMARY KEY (id);

ALTER TABLE geography.city
    ADD CONSTRAINT fk_city_country FOREIGN KEY (country_id) REFERENCES geography.country (id);
CREATE INDEX idx_city_country_id ON geography.city (country_id);

ALTER TABLE geography.country_translation
    ADD CONSTRAINT fk_country_translation_country
        FOREIGN KEY (country_id) REFERENCES geography.country (id) ON DELETE CASCADE,
    ADD CONSTRAINT uq_country_translation_country_language UNIQUE (country_id, language_code);

ALTER TABLE geography.city_translation
    ADD CONSTRAINT fk_city_translation_city
        FOREIGN KEY (city_id) REFERENCES geography.city (id) ON DELETE CASCADE,
    ADD CONSTRAINT uq_city_translation_city_language UNIQUE (city_id, language_code);

-- ---------------------------------------------------------------------------
-- 4. gamefication: archetype
-- ---------------------------------------------------------------------------
ALTER TABLE gamefication.archetype_translation
    ADD COLUMN uuid_id        UUID NOT NULL DEFAULT gen_random_uuid(),
    ADD COLUMN archetype_uuid UUID;
UPDATE gamefication.archetype_translation t SET archetype_uuid = a.uuid_id
    FROM gamefication.archetype a WHERE a.id = t.archetype_id;
ALTER TABLE gamefication.archetype_translation ALTER COLUMN archetype_uuid SET NOT NULL;
ALTER TABLE gamefication.archetype_translation
    DROP CONSTRAINT fk_archetype_translation_archetype,
    DROP CONSTRAINT uq_archetype_translation_archetype_language,
    DROP COLUMN archetype_id,
    DROP COLUMN id;
ALTER TABLE gamefication.archetype_translation RENAME COLUMN archetype_uuid TO archetype_id;
ALTER TABLE gamefication.archetype_translation RENAME COLUMN uuid_id        TO id;

ALTER TABLE gamefication.user_archetype
    ADD COLUMN uuid_id        UUID NOT NULL DEFAULT gen_random_uuid(),
    ADD COLUMN archetype_uuid UUID;
UPDATE gamefication.user_archetype t SET archetype_uuid = a.uuid_id
    FROM gamefication.archetype a WHERE a.id = t.archetype_id;
ALTER TABLE gamefication.user_archetype ALTER COLUMN archetype_uuid SET NOT NULL;
ALTER TABLE gamefication.user_archetype
    DROP CONSTRAINT fk_user_archetype_archetype,
    DROP CONSTRAINT uq_user_archetype_user_archetype,
    DROP COLUMN archetype_id,
    DROP COLUMN id;
ALTER TABLE gamefication.user_archetype RENAME COLUMN archetype_uuid TO archetype_id;
ALTER TABLE gamefication.user_archetype RENAME COLUMN uuid_id        TO id;

ALTER TABLE gamefication.archetype DROP COLUMN id;
ALTER TABLE gamefication.archetype RENAME COLUMN uuid_id TO id;
ALTER TABLE gamefication.archetype ADD PRIMARY KEY (id);

ALTER TABLE gamefication.archetype_translation
    ADD PRIMARY KEY (id),
    ADD CONSTRAINT fk_archetype_translation_archetype
        FOREIGN KEY (archetype_id) REFERENCES gamefication.archetype (id),
    ADD CONSTRAINT uq_archetype_translation_archetype_language UNIQUE (archetype_id, language_code);

ALTER TABLE gamefication.user_archetype
    ADD PRIMARY KEY (id),
    ADD CONSTRAINT fk_user_archetype_archetype
        FOREIGN KEY (archetype_id) REFERENCES gamefication.archetype (id),
    ADD CONSTRAINT uq_user_archetype_user_archetype UNIQUE (user_id, archetype_id);

-- ---------------------------------------------------------------------------
-- 5. gamefication: rank
-- ---------------------------------------------------------------------------
ALTER TABLE gamefication.rank_translation
    ADD COLUMN uuid_id   UUID NOT NULL DEFAULT gen_random_uuid(),
    ADD COLUMN rank_uuid UUID;
UPDATE gamefication.rank_translation t SET rank_uuid = r.uuid_id
    FROM gamefication.rank r WHERE r.id = t.rank_id;
ALTER TABLE gamefication.rank_translation ALTER COLUMN rank_uuid SET NOT NULL;
ALTER TABLE gamefication.rank_translation
    DROP CONSTRAINT fk_rank_translation_rank,
    DROP CONSTRAINT uq_rank_translation_rank_language,
    DROP COLUMN rank_id,
    DROP COLUMN id;
ALTER TABLE gamefication.rank_translation RENAME COLUMN rank_uuid TO rank_id;
ALTER TABLE gamefication.rank_translation RENAME COLUMN uuid_id   TO id;

ALTER TABLE gamefication.rank DROP COLUMN id;
ALTER TABLE gamefication.rank RENAME COLUMN uuid_id TO id;
ALTER TABLE gamefication.rank ADD PRIMARY KEY (id);

ALTER TABLE gamefication.rank_translation
    ADD PRIMARY KEY (id),
    ADD CONSTRAINT fk_rank_translation_rank
        FOREIGN KEY (rank_id) REFERENCES gamefication.rank (id),
    ADD CONSTRAINT uq_rank_translation_rank_language UNIQUE (rank_id, language_code);

-- ---------------------------------------------------------------------------
-- 6. gamefication: achievement_condition (own id only; achievement_id is already UUID)
-- ---------------------------------------------------------------------------
ALTER TABLE gamefication.achievement_condition ADD COLUMN uuid_id UUID NOT NULL DEFAULT gen_random_uuid();
ALTER TABLE gamefication.achievement_condition DROP COLUMN id;
ALTER TABLE gamefication.achievement_condition RENAME COLUMN uuid_id TO id;
ALTER TABLE gamefication.achievement_condition ADD PRIMARY KEY (id);

-- ---------------------------------------------------------------------------
-- 7. reference: name pools (own id only; group ids stay INTEGER)
-- ---------------------------------------------------------------------------
ALTER TABLE reference.first_name_translation ADD COLUMN uuid_id UUID NOT NULL DEFAULT gen_random_uuid();
ALTER TABLE reference.first_name_translation DROP COLUMN id;
ALTER TABLE reference.first_name_translation RENAME COLUMN uuid_id TO id;
ALTER TABLE reference.first_name_translation ADD PRIMARY KEY (id);

ALTER TABLE reference.last_name_translation ADD COLUMN uuid_id UUID NOT NULL DEFAULT gen_random_uuid();
ALTER TABLE reference.last_name_translation DROP COLUMN id;
ALTER TABLE reference.last_name_translation RENAME COLUMN uuid_id TO id;
ALTER TABLE reference.last_name_translation ADD PRIMARY KEY (id);
