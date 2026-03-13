-- Create a global sequence for the counter
CREATE SEQUENCE IF NOT EXISTS public.global_link_counter
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 20; -- Cache values in memory for higher performance
