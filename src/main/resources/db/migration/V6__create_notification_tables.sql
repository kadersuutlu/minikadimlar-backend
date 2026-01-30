CREATE TABLE IF NOT EXISTS device_tokens (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    provider VARCHAR(50) NOT NULL,
    token TEXT NOT NULL,
    platform VARCHAR(20) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    last_seen_at TIMESTAMP NULL
);

ALTER TABLE device_tokens ADD COLUMN IF NOT EXISTS created_at TIMESTAMP;
ALTER TABLE device_tokens ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP;
ALTER TABLE device_tokens ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP;

CREATE UNIQUE INDEX IF NOT EXISTS ux_device_tokens_user_token ON device_tokens (user_id, token);
CREATE INDEX IF NOT EXISTS ix_device_tokens_user_active ON device_tokens (user_id, is_active);

CREATE TABLE IF NOT EXISTS notifications (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    body TEXT NOT NULL,
    type VARCHAR(50) NULL,
    data TEXT NULL,
    source_type VARCHAR(50) NULL,
    source_id BIGINT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE
);

ALTER TABLE notifications ADD COLUMN IF NOT EXISTS created_at TIMESTAMP;
ALTER TABLE notifications ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP;
ALTER TABLE notifications ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP;

CREATE INDEX IF NOT EXISTS ix_notifications_user_created_at ON notifications (user_id, created_at DESC);
CREATE INDEX IF NOT EXISTS ix_notifications_user_is_read ON notifications (user_id, is_read);

CREATE UNIQUE INDEX IF NOT EXISTS ux_notifications_user_source ON notifications (user_id, source_type, source_id);

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.table_constraints tc
        JOIN information_schema.key_column_usage kcu
          ON tc.constraint_name = kcu.constraint_name
         AND tc.constraint_schema = kcu.constraint_schema
        WHERE tc.table_schema = 'public'
          AND tc.table_name = 'device_tokens'
          AND tc.constraint_type = 'FOREIGN KEY'
          AND kcu.column_name = 'user_id'
    ) THEN
        ALTER TABLE device_tokens
        ADD CONSTRAINT fk_device_tokens_user_id
        FOREIGN KEY (user_id) REFERENCES users (id);
    END IF;
END $$;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.table_constraints tc
        JOIN information_schema.key_column_usage kcu
          ON tc.constraint_name = kcu.constraint_name
         AND tc.constraint_schema = kcu.constraint_schema
        WHERE tc.table_schema = 'public'
          AND tc.table_name = 'notifications'
          AND tc.constraint_type = 'FOREIGN KEY'
          AND kcu.column_name = 'user_id'
    ) THEN
        ALTER TABLE notifications
        ADD CONSTRAINT fk_notifications_user_id
        FOREIGN KEY (user_id) REFERENCES users (id);
    END IF;
END $$;
