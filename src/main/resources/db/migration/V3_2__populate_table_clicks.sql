DELETE FROM public.clicks;

-- Populate the clicks table with initial data
INSERT INTO public.clicks (short_url, clicked_at)
VALUES 
('example1', '2024-03-25 11:00:00'),
('example1', '2024-03-25 12:30:00'),
('example3', '2024-03-24 19:00:00'),
('example2', '2024-03-25 10:00:00');