-- Drop the tables if they exist to avoid conflicts when running the script
DROP TABLE IF EXISTS public.links;

-- Create the URL mappings table with an additional column for the date of creation
CREATE TABLE IF NOT EXISTS public.links
(
    id SERIAL PRIMARY KEY,
    long_url TEXT NOT NULL,
    short_url VARCHAR(255) UNIQUE NOT NULL,
    created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT NOW()
)
TABLESPACE pg_default;
