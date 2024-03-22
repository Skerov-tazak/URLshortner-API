DELETE FROM public.links;

-- Populate the URL mappings table with initial data
INSERT INTO public.links (long_url, short_url)
VALUES 
('https://www.youtube.com/watch?v=jvqFAi7vkBc', 'example1'),
('https://lk.mimuw.edu.pl/en/studenci/informacje-podstawowe', 'example2'),
('https://www.uw.edu.pl/uniwersytet/fakty-i-liczby/', 'example3');
