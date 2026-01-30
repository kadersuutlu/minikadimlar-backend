ALTER TABLE notifications ADD COLUMN IF NOT EXISTS created_at TIMESTAMP;
ALTER TABLE notifications ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP;
ALTER TABLE notifications ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP;

ALTER TABLE device_tokens ADD COLUMN IF NOT EXISTS created_at TIMESTAMP;
ALTER TABLE device_tokens ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP;
ALTER TABLE device_tokens ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP;

DROP INDEX IF EXISTS ix_notifications_user_created_at;
CREATE INDEX IF NOT EXISTS ix_notifications_user_created_at ON notifications (user_id, created_at DESC);
