ALTER TABLE health_categories ADD COLUMN IF NOT EXISTS created_at TIMESTAMP;
ALTER TABLE health_categories ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP;
ALTER TABLE health_categories ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP;

UPDATE health_categories
SET created_at = COALESCE(created_at, CURRENT_TIMESTAMP)
WHERE created_at IS NULL;
