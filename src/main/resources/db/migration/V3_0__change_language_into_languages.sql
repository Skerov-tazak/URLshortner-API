-- Renaming the table from 'language' to 'languages'
<<<<<<< HEAD
=======

DROP TABLE IF EXISTS public.languages;
>>>>>>> e97a7b8 (New database, better clicks)
ALTER TABLE public.language
RENAME TO languages;

-- Renaming the primary key constraint from 'language_pkey' to 'languages_pkey'
ALTER TABLE public.languages
RENAME CONSTRAINT language_pkey TO languages_pkey;
