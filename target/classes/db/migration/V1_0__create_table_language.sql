-- Table: public.language

DROP TABLE IF EXISTS public.language;

CREATE TABLE IF NOT EXISTS public.language
(
    code character(2) COLLATE pg_catalog."default" NOT NULL,
    CONSTRAINT language_pkey PRIMARY KEY (code)
)

    TABLESPACE pg_default;
