UPDATE public.links
SET user_id = (SELECT min(id) FROM users)
WHERE user_id IS NULL;
