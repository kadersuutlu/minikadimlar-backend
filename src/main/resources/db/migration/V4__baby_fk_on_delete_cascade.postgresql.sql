DO $$
DECLARE
    r RECORD;
BEGIN
    FOR r IN (
        SELECT con.conname, con.conrelid::regclass AS table_name
        FROM pg_constraint con
        WHERE con.contype = 'f'
          AND con.confrelid = 'babies'::regclass
          AND EXISTS (
              SELECT 1
              FROM unnest(con.conkey) k
              JOIN pg_attribute a
                ON a.attnum = k AND a.attrelid = con.conrelid
              WHERE a.attname = 'baby_id'
          )
          AND pg_get_constraintdef(con.oid) NOT LIKE '%ON DELETE CASCADE%'
    )
    LOOP
        EXECUTE format(
            'ALTER TABLE %s DROP CONSTRAINT %I',
            r.table_name,
            r.conname
        );

        EXECUTE format(
            'ALTER TABLE %s ADD CONSTRAINT %I
             FOREIGN KEY (baby_id) REFERENCES babies(id) ON DELETE CASCADE',
            r.table_name,
            r.conname
        );
    END LOOP;
END $$;
