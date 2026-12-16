CREATE SCHEMA IF NOT EXISTS notification;

-- recipient_id / actor_id / target_id / ref_id intentionally have no FK: they live in other schemas
-- (modules may be split into services later).
CREATE TABLE notification.notification (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    recipient_id UUID         NOT NULL,
    actor_id     UUID,
    type         VARCHAR(32)  NOT NULL,
    target_type  VARCHAR(32)  NOT NULL,
    target_id    UUID         NOT NULL,
    ref_id       UUID,
    preview      VARCHAR(255),
    is_read      BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at   TIMESTAMPTZ  NOT NULL
);

CREATE INDEX idx_notification_recipient ON notification.notification (recipient_id, created_at DESC);
CREATE INDEX idx_notification_recipient_unread ON notification.notification (recipient_id) WHERE is_read = FALSE;
