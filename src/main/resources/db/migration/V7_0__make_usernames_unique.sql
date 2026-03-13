-- 1. Append the database ID to all current usernames
-- This ensures all existing data matches the new "username_ID" format
-- and guarantees uniqueness before we add the constraint.
UPDATE public.users SET preferred_username = preferred_username || '_' || id;

-- 2. Add the unique constraint
ALTER TABLE public.users ADD CONSTRAINT users_preferred_username_key UNIQUE (preferred_username);
