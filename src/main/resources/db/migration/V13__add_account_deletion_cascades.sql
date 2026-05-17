CREATE OR REPLACE FUNCTION public.ensure_fk_on_delete_cascade(
    child_table_name text,
    child_column_name text,
    parent_table_name text
) RETURNS void
LANGUAGE plpgsql
AS $$
DECLARE
    child_table_oid oid;
    parent_table_oid oid;
    constraint_record record;
BEGIN
    child_table_oid := to_regclass(child_table_name);
    parent_table_oid := to_regclass(parent_table_name);

    IF child_table_oid IS NULL OR parent_table_oid IS NULL THEN
        RETURN;
    END IF;

    FOR constraint_record IN
        SELECT
            c.conname,
            child_column.attname AS child_column,
            parent_column.attname AS parent_column,
            c.confdeltype
        FROM pg_constraint c
        JOIN pg_attribute child_column
            ON child_column.attrelid = c.conrelid
           AND child_column.attnum = c.conkey[1]
        JOIN pg_attribute parent_column
            ON parent_column.attrelid = c.confrelid
           AND parent_column.attnum = c.confkey[1]
        WHERE c.contype = 'f'
          AND c.conrelid = child_table_oid
          AND c.confrelid = parent_table_oid
          AND array_length(c.conkey, 1) = 1
          AND child_column.attname = child_column_name
    LOOP
        IF constraint_record.confdeltype <> 'c' THEN
            EXECUTE format(
                'ALTER TABLE %s DROP CONSTRAINT %I',
                child_table_oid::regclass,
                constraint_record.conname
            );

            EXECUTE format(
                'ALTER TABLE %s ADD CONSTRAINT %I FOREIGN KEY (%I) REFERENCES %s (%I) ON DELETE CASCADE',
                child_table_oid::regclass,
                constraint_record.conname,
                constraint_record.child_column,
                parent_table_oid::regclass,
                constraint_record.parent_column
            );
        END IF;
    END LOOP;
END;
$$;

SELECT public.ensure_fk_on_delete_cascade('public.babies', 'user_id', 'public.users');
SELECT public.ensure_fk_on_delete_cascade('public.notifications', 'user_id', 'public.users');
SELECT public.ensure_fk_on_delete_cascade('public.device_tokens', 'user_id', 'public.users');
SELECT public.ensure_fk_on_delete_cascade('public.reading_lists', 'user_id', 'public.users');
SELECT public.ensure_fk_on_delete_cascade('public."userRoles"', 'user_id', 'public.users');
SELECT public.ensure_fk_on_delete_cascade('public.user_roles', 'user_id', 'public.users');

SELECT public.ensure_fk_on_delete_cascade('public.events', 'baby_id', 'public.babies');
SELECT public.ensure_fk_on_delete_cascade('public.first_moments', 'baby_id', 'public.babies');
SELECT public.ensure_fk_on_delete_cascade('public.health_tracking', 'baby_id', 'public.babies');
SELECT public.ensure_fk_on_delete_cascade('public."diaperTracking"', 'baby_id', 'public.babies');
SELECT public.ensure_fk_on_delete_cascade('public.diaper_tracking', 'baby_id', 'public.babies');
SELECT public.ensure_fk_on_delete_cascade('public."sleepTracking"', 'baby_id', 'public.babies');
SELECT public.ensure_fk_on_delete_cascade('public.sleep_tracking', 'baby_id', 'public.babies');
SELECT public.ensure_fk_on_delete_cascade('public.nutrition_tracking', 'baby_id', 'public.babies');
SELECT public.ensure_fk_on_delete_cascade('public.head_circumference_tracking', 'baby_id', 'public.babies');
SELECT public.ensure_fk_on_delete_cascade('public.height_tracking', 'baby_id', 'public.babies');
SELECT public.ensure_fk_on_delete_cascade('public.weight_tracking', 'baby_id', 'public.babies');

SELECT public.ensure_fk_on_delete_cascade('public.breastfeeding_tracking', 'id', 'public.nutrition_tracking');
SELECT public.ensure_fk_on_delete_cascade('public.bottlefeeding_tracking', 'id', 'public.nutrition_tracking');

DROP FUNCTION public.ensure_fk_on_delete_cascade(text, text, text);
