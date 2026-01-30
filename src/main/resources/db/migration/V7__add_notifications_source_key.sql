ALTER TABLE notifications ADD COLUMN IF NOT EXISTS source_key VARCHAR(50);

DROP INDEX IF EXISTS ux_notifications_user_source;

CREATE UNIQUE INDEX IF NOT EXISTS ux_notifications_user_source ON notifications (user_id, source_type, source_id, source_key);
