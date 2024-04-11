DELETE FROM public.users;

INSERT INTO public.users (email, family_name, given_name, name, preferred_username)
VALUES
('ja.kowalski1@student.uw.edu.pl', 'Kowalski', 'Jan', 'Jan Kowalski', 'ja.kowalski1'),
('an123456@students.mimuw.edu.pl', 'Nowak', 'Anna', 'Anna Nowak', 'an.nowak3'),
('jo.titor10@student.uw.edu.pl', 'Titor', 'John', 'John Titor', 'jo.titor1'),
('qu.dingle2@student.uw.edu.pl', 'Dingle', 'Quandale', 'Quandale Dingle', 'qu.dingle2'),
('kp654321@students.mimuw.edu.pl', 'Parker', 'Kevin', 'Kevin Parker', 'ke.parker8');