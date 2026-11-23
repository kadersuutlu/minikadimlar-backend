-- Bilgi tabanında cevabı bulunamayan sorular. İçerik ekibi eksik konuları buradan görür.
-- KVKK: kullanıcı bilgisi tutulmaz, sadece soru metni ve tarih.
CREATE TABLE IF NOT EXISTS public.chatbot_unanswered_queries (
                                                                 id BIGSERIAL PRIMARY KEY,
                                                                 query_text VARCHAR(500) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT now()
    );
CREATE INDEX IF NOT EXISTS idx_chatbot_unanswered_created_at ON public.chatbot_unanswered_queries (created_at);