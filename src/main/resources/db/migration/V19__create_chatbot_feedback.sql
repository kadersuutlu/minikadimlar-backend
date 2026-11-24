-- Chatbot cevapları için "faydalı mı?" geri bildirimi.
-- KVKK: kullanıcı bilgisi tutulmaz, sadece makale ve faydalı/değil bilgisi.
CREATE TABLE IF NOT EXISTS public.chatbot_feedback (
                                                       id BIGSERIAL PRIMARY KEY,
                                                       knowledge_id BIGINT NOT NULL REFERENCES public.knowledge_base(id) ON DELETE CASCADE,
    helpful BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT now()
    );
CREATE INDEX IF NOT EXISTS idx_chatbot_feedback_knowledge_id ON public.chatbot_feedback (knowledge_id);