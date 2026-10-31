-- E-posta doğrulama alanları.
-- Mevcut kullanıcılar doğrulanmış sayılır (DEFAULT TRUE), böylece kimse hesabından kilitlenmez.
-- users tablosu yoksa (sıfırdan kurulum) bu adım atlanır; tabloyu Hibernate entity'den oluşturur.
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.tables
               WHERE table_schema = 'public' AND table_name = 'users') THEN

        ALTER TABLE public.users
            ADD COLUMN IF NOT EXISTS email_verified BOOLEAN NOT NULL DEFAULT TRUE;

        ALTER TABLE public.users
            ADD COLUMN IF NOT EXISTS email_verification_code_hash VARCHAR(100);

        ALTER TABLE public.users
            ADD COLUMN IF NOT EXISTS email_verification_expires_at TIMESTAMP(6) WITH TIME ZONE;

        ALTER TABLE public.users
            ADD COLUMN IF NOT EXISTS email_verification_sent_at TIMESTAMP(6) WITH TIME ZONE;

        ALTER TABLE public.users
            ADD COLUMN IF NOT EXISTS email_verification_attempts INTEGER;
    END IF;
END $$;
