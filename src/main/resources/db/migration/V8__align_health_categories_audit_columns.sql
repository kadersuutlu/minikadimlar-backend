ALTER TABLE health_categories ADD COLUMN IF NOT EXISTS createdAt TIMESTAMP;
ALTER TABLE health_categories ADD COLUMN IF NOT EXISTS updatedAt TIMESTAMP;
ALTER TABLE health_categories ADD COLUMN IF NOT EXISTS deletedAt TIMESTAMP;

UPDATE health_categories
SET createdAt = COALESCE(createdAt, CURRENT_TIMESTAMP)
WHERE createdAt IS NULL;
