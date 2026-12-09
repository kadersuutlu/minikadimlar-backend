-- İçerik onay takibi: kim, ne zaman onayladı.
ALTER TABLE public.knowledge_base ADD COLUMN IF NOT EXISTS approved_at TIMESTAMP;
ALTER TABLE public.knowledge_base ADD COLUMN IF NOT EXISTS approved_by VARCHAR(255);

-- Yönetim kararı: hiçbir içerik otomatik onaylı olmaz. Admin kontrol edip tek tek açar.
UPDATE public.knowledge_base SET approved = FALSE, approved_at = NULL, approved_by = NULL;
