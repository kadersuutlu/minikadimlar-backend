 DO $$
 BEGIN
     IF EXISTS (
         SELECT 1 FROM information_schema.columns
         WHERE table_schema='public' AND table_name='health_categories' AND column_name='createdat'
     ) THEN
         ALTER TABLE health_categories ADD COLUMN IF NOT EXISTS created_at TIMESTAMP;
         EXECUTE 'UPDATE health_categories SET created_at = COALESCE(created_at, createdat) WHERE created_at IS NULL';
         ALTER TABLE health_categories DROP COLUMN createdat CASCADE;
     END IF;

     IF EXISTS (
         SELECT 1 FROM information_schema.columns
         WHERE table_schema='public' AND table_name='health_categories' AND column_name='updatedat'
     ) THEN
         ALTER TABLE health_categories ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP;
         EXECUTE 'UPDATE health_categories SET updated_at = COALESCE(updated_at, updatedat) WHERE updated_at IS NULL';
         ALTER TABLE health_categories DROP COLUMN updatedat CASCADE;
     END IF;

     IF EXISTS (
         SELECT 1 FROM information_schema.columns
         WHERE table_schema='public' AND table_name='health_categories' AND column_name='deletedat'
     ) THEN
         ALTER TABLE health_categories ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP;
         EXECUTE 'UPDATE health_categories SET deleted_at = COALESCE(deleted_at, deletedat) WHERE deleted_at IS NULL';
         ALTER TABLE health_categories DROP COLUMN deletedat CASCADE;
     END IF;
 END $$;

 DO $$
 BEGIN
     IF EXISTS (
         SELECT 1 FROM information_schema.columns
         WHERE table_schema='public' AND table_name='notifications' AND column_name='createdat'
     ) THEN
         ALTER TABLE notifications ADD COLUMN IF NOT EXISTS created_at TIMESTAMP;
         EXECUTE 'UPDATE notifications SET created_at = COALESCE(created_at, createdat) WHERE created_at IS NULL';
         ALTER TABLE notifications DROP COLUMN createdat CASCADE;
     END IF;

     IF EXISTS (
         SELECT 1 FROM information_schema.columns
         WHERE table_schema='public' AND table_name='notifications' AND column_name='updatedat'
     ) THEN
         ALTER TABLE notifications ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP;
         EXECUTE 'UPDATE notifications SET updated_at = COALESCE(updated_at, updatedat) WHERE updated_at IS NULL';
         ALTER TABLE notifications DROP COLUMN updatedat CASCADE;
     END IF;

     IF EXISTS (
         SELECT 1 FROM information_schema.columns
         WHERE table_schema='public' AND table_name='notifications' AND column_name='deletedat'
     ) THEN
         ALTER TABLE notifications ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP;
         EXECUTE 'UPDATE notifications SET deleted_at = COALESCE(deleted_at, deletedat) WHERE deleted_at IS NULL';
         ALTER TABLE notifications DROP COLUMN deletedat CASCADE;
     END IF;
 END $$;

 DO $$
 BEGIN
     IF EXISTS (
         SELECT 1 FROM information_schema.columns
         WHERE table_schema='public' AND table_name='device_tokens' AND column_name='createdat'
     ) THEN
         ALTER TABLE device_tokens ADD COLUMN IF NOT EXISTS created_at TIMESTAMP;
         EXECUTE 'UPDATE device_tokens SET created_at = COALESCE(created_at, createdat) WHERE created_at IS NULL';
         ALTER TABLE device_tokens DROP COLUMN createdat CASCADE;
     END IF;

     IF EXISTS (
         SELECT 1 FROM information_schema.columns
         WHERE table_schema='public' AND table_name='device_tokens' AND column_name='updatedat'
     ) THEN
         ALTER TABLE device_tokens ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP;
         EXECUTE 'UPDATE device_tokens SET updated_at = COALESCE(updated_at, updatedat) WHERE updated_at IS NULL';
         ALTER TABLE device_tokens DROP COLUMN updatedat CASCADE;
     END IF;

     IF EXISTS (
         SELECT 1 FROM information_schema.columns
         WHERE table_schema='public' AND table_name='device_tokens' AND column_name='deletedat'
     ) THEN
         ALTER TABLE device_tokens ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP;
         EXECUTE 'UPDATE device_tokens SET deleted_at = COALESCE(deleted_at, deletedat) WHERE deleted_at IS NULL';
         ALTER TABLE device_tokens DROP COLUMN deletedat CASCADE;
     END IF;
 END $$;
