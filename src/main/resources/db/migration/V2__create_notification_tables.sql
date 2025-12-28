CREATE TABLE IF NOT EXISTS device_tokens (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    provider VARCHAR(50) NOT NULL,
    token TEXT NOT NULL,
    platform VARCHAR(20) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    last_seen_at TIMESTAMP NULL,

    createdAt TIMESTAMP NULL,
    updatedAt TIMESTAMP NULL,
    deletedAt TIMESTAMP NULL,

    CONSTRAINT fk_device_tokens_user_id FOREIGN KEY (user_id) REFERENCES users (id)
);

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
    source_key VARCHAR(50) NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,

    createdAt TIMESTAMP NULL,
    updatedAt TIMESTAMP NULL,
    deletedAt TIMESTAMP NULL,

    CONSTRAINT fk_notifications_user_id FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE INDEX IF NOT EXISTS ix_notifications_user_created_at ON notifications (user_id, createdAt DESC);
CREATE INDEX IF NOT EXISTS ix_notifications_user_is_read ON notifications (user_id, is_read);

CREATE UNIQUE INDEX IF NOT EXISTS ux_notifications_user_source ON notifications (user_id, source_type, source_id, source_key);
