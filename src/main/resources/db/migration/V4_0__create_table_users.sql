-- Drop table to avoid conflicts.
DROP TABLE IF EXISTS public.users;

-- The fields are based on the claims recovered from the OAuth service.
-- The only exception is the id, which is here for ease of use.
-- Every column name agrees with the name of its corresponding claim, though
-- "name" may light up in IDEs due to it being a non-reserved keyword, which 
-- means it is safe to use as a column name but has special meaning in other contexts.
-- The only additional column (the same as in clicks) is "created_at", 
-- which can be useful for statistics.
CREATE TABLE IF NOT EXISTS public.users
(
    id SERIAL PRIMARY KEY,
    -- The email is made unique, it could be a primary key but the PK is made 
    -- separate due to storing the email as a VARCHAR.
    email VARCHAR(255) NOT NULL UNIQUE,
    family_name VARCHAR(255) NOT NULL,
    given_name VARCHAR(255) NOT NULL,
    name VARCHAR(512) NOT NULL,
    preferred_username VARCHAR(255) NOT NULL,
    created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT NOW()
)
TABLESPACE pg_default;
