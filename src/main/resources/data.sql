-- Seed data for Class Offering Booking System

-- Insert Teachers
INSERT INTO users (name, role, timezone) VALUES
    ('Alice', 'TEACHER', 'Asia/Tokyo'),
    ('Bob', 'TEACHER', 'Europe/London');

-- Insert Parents
INSERT INTO users (name, role, timezone) VALUES
    ('Charlie', 'PARENT', 'America/New_York'),
    ('Diana', 'PARENT', 'Asia/Kolkata');

-- Insert Offering by Alice (teacher_id = 1)
INSERT INTO offerings (title, teacher_id) VALUES
    ('Introduction to Python', 1);

-- Insert Sessions for Offering 1 (offering_id = 1) in UTC
INSERT INTO sessions (offering_id, start_time, end_time) VALUES
    (1, '2026-06-01 09:00:00+00:00', '2026-06-01 10:00:00+00:00'),
    (1, '2026-06-08 09:00:00+00:00', '2026-06-08 10:00:00+00:00');