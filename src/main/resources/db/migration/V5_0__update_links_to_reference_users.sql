ALTER TABLE public.links
<<<<<<< HEAD
ADD COLUMN user_id INTEGER REFERENCES public.users(id) ON DELETE CASCADE;
=======
ADD COLUMN user_id INTEGER REFERENCES public.users(id) ON DELETE CASCADE;
>>>>>>> e97a7b8 (New database, better clicks)
