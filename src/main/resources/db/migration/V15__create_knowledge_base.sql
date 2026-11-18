-- Chatbot bilgi tabanı (soru-cevap havuzu).
-- Arama PostgreSQL'in yerleşik Türkçe metin aramasıyla yapılır; ek eklenti gerekmez.
CREATE TABLE IF NOT EXISTS public.knowledge_base (
    id          BIGSERIAL PRIMARY KEY,
    question    TEXT         NOT NULL,
    answer      TEXT         NOT NULL,
    age_range   VARCHAR(50),
    source      VARCHAR(255),
    urgent      BOOLEAN      NOT NULL DEFAULT FALSE,
    approved    BOOLEAN      NOT NULL DEFAULT FALSE,
    content_id  BIGINT,
    created_at  TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at  TIMESTAMP    NOT NULL DEFAULT now(),
    -- Soru başlığı cevaptan daha ağırlıklı aranır (A > B)
    search_vector tsvector GENERATED ALWAYS AS (
        setweight(to_tsvector('turkish'::regconfig, coalesce(question, '')), 'A') ||
        setweight(to_tsvector('turkish'::regconfig, coalesce(answer, '')), 'B')
    ) STORED
);

CREATE INDEX IF NOT EXISTS idx_knowledge_base_search ON public.knowledge_base USING GIN (search_vector);

-- Mevcut ebeveyn makalelerini bilgi tabanına aktar (masallar hariç).
-- contents tablosu yoksa (sıfırdan kurulum) bu adım atlanır.
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.tables
               WHERE table_schema = 'public' AND table_name = 'contents') THEN
        INSERT INTO public.knowledge_base (question, answer, source, approved, content_id)
        SELECT c.title, c.text, 'Minik Adımlar içerik', TRUE, c.id
        FROM public.contents c
        WHERE c.content_audience = 'PARENT'
          AND NOT EXISTS (SELECT 1 FROM public.knowledge_base k WHERE k.content_id = c.id);
    END IF;
END $$;
