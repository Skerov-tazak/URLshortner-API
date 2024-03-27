-- Drop the tables if they exist to avoid conflicts when running the script
DROP TABLE IF EXISTS public.clicks;

-- Create the clicks table containing id of click, clicked short_url, and the timestamp of the click
CREATE TABLE IF NOT EXISTS public.clicks
(
    id SERIAL PRIMARY KEY,
    short_url VARCHAR(255) NOT NULL,
    clicked_at TIMESTAMP WITHOUT TIME ZONE DEFAULT NOW()
)
TABLESPACE pg_default;
