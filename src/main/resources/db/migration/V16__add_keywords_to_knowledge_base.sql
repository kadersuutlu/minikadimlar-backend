-- Bilgi tabanına anahtar kelimeler alanı.
-- Türkçe fiil çekimleri (ağlıyor / ağlama) kök olarak eşleşmediği için,
-- içerik ekibi her soruya kullanıcıların yazabileceği kelime çeşitlerini buraya ekler.
ALTER TABLE public.knowledge_base ADD COLUMN IF NOT EXISTS keywords TEXT;

DROP INDEX IF EXISTS idx_knowledge_base_search;
ALTER TABLE public.knowledge_base DROP COLUMN IF EXISTS search_vector;
ALTER TABLE public.knowledge_base ADD COLUMN search_vector tsvector GENERATED ALWAYS AS (
    setweight(to_tsvector('turkish'::regconfig, coalesce(question, '')), 'A') ||
    setweight(to_tsvector('turkish'::regconfig, coalesce(keywords, '')), 'A') ||
    setweight(to_tsvector('turkish'::regconfig, coalesce(answer, '')), 'B')
    ) STORED;
CREATE INDEX IF NOT EXISTS idx_knowledge_base_search ON public.knowledge_base USING GIN (search_vector);