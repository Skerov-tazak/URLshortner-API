CREATE TYPE link_type AS ENUM ('random', 'custom');
ALTER TABLE public.links 
ADD COLUMN status link_type NOT NULL DEFAULT 'random';
CREATE INDEX idx_user_special_links 
ON public.links (user_id) 
WHERE status = 'random';

-- DROP ALL LINKS LEGNTH 6!!
