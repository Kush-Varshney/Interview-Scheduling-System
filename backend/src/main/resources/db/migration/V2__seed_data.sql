-- Seed data for Interview Scheduling System
-- This script populates the database with sample data for testing

USE interview_scheduler;

-- ============================================
-- SEED INTERVIEWERS
-- ============================================
INSERT INTO interviewers (name, email, department, max_interviews_per_week, active) VALUES
    ('Alice Johnson', 'alice.johnson@company.com', 'Engineering', 15, TRUE),
    ('Bob Smith', 'bob.smith@company.com', 'Engineering', 10, TRUE),
    ('Carol Williams', 'carol.williams@company.com', 'Product', 12, TRUE),
    ('David Brown', 'david.brown@company.com', 'Design', 8, TRUE),
    ('Emma Davis', 'emma.davis@company.com', 'Engineering', 10, TRUE);

-- ============================================
-- SEED WEEKLY AVAILABILITY
-- ============================================
-- Alice: Monday-Friday, 9 AM - 5 PM, 1-hour slots
INSERT INTO weekly_availability (interviewer_id, day_of_week, start_time, end_time, slot_duration_minutes, active) VALUES
    (1, 'MONDAY', '09:00:00', '17:00:00', 60, TRUE),
    (1, 'TUESDAY', '09:00:00', '17:00:00', 60, TRUE),
    (1, 'WEDNESDAY', '09:00:00', '17:00:00', 60, TRUE),
    (1, 'THURSDAY', '09:00:00', '17:00:00', 60, TRUE),
    (1, 'FRIDAY', '09:00:00', '17:00:00', 60, TRUE);

-- Bob: Monday, Wednesday, Friday, 10 AM - 4 PM, 45-minute slots
INSERT INTO weekly_availability (interviewer_id, day_of_week, start_time, end_time, slot_duration_minutes, active) VALUES
    (2, 'MONDAY', '10:00:00', '16:00:00', 45, TRUE),
    (2, 'WEDNESDAY', '10:00:00', '16:00:00', 45, TRUE),
    (2, 'FRIDAY', '10:00:00', '16:00:00', 45, TRUE);

-- Carol: Tuesday and Thursday, 11 AM - 6 PM, 1-hour slots
INSERT INTO weekly_availability (interviewer_id, day_of_week, start_time, end_time, slot_duration_minutes, active) VALUES
    (3, 'TUESDAY', '11:00:00', '18:00:00', 60, TRUE),
    (3, 'THURSDAY', '11:00:00', '18:00:00', 60, TRUE);

-- David: Monday-Thursday, 2 PM - 6 PM, 30-minute slots
INSERT INTO weekly_availability (interviewer_id, day_of_week, start_time, end_time, slot_duration_minutes, active) VALUES
    (4, 'MONDAY', '14:00:00', '18:00:00', 30, TRUE),
    (4, 'TUESDAY', '14:00:00', '18:00:00', 30, TRUE),
    (4, 'WEDNESDAY', '14:00:00', '18:00:00', 30, TRUE),
    (4, 'THURSDAY', '14:00:00', '18:00:00', 30, TRUE);

-- Emma: Monday-Friday, 8 AM - 12 PM, 1-hour slots
INSERT INTO weekly_availability (interviewer_id, day_of_week, start_time, end_time, slot_duration_minutes, active) VALUES
    (5, 'MONDAY', '08:00:00', '12:00:00', 60, TRUE),
    (5, 'TUESDAY', '08:00:00', '12:00:00', 60, TRUE),
    (5, 'WEDNESDAY', '08:00:00', '12:00:00', 60, TRUE),
    (5, 'THURSDAY', '08:00:00', '12:00:00', 60, TRUE),
    (5, 'FRIDAY', '08:00:00', '12:00:00', 60, TRUE);

-- ============================================
-- SEED CANDIDATES
-- ============================================
INSERT INTO candidates (name, email, phone, position, has_booked_slot) VALUES
    ('John Doe', 'john.doe@email.com', '+1-555-0101', 'Senior Software Engineer', FALSE),
    ('Jane Smith', 'jane.smith@email.com', '+1-555-0102', 'Product Manager', FALSE),
    ('Mike Johnson', 'mike.johnson@email.com', '+1-555-0103', 'Frontend Developer', FALSE),
    ('Sarah Wilson', 'sarah.wilson@email.com', '+1-555-0104', 'UX Designer', FALSE),
    ('Tom Anderson', 'tom.anderson@email.com', '+1-555-0105', 'Backend Developer', FALSE),
    ('Lisa Chen', 'lisa.chen@email.com', '+1-555-0106', 'Data Engineer', FALSE),
    ('James Taylor', 'james.taylor@email.com', '+1-555-0107', 'DevOps Engineer', FALSE),
    ('Emily Brown', 'emily.brown@email.com', '+1-555-0108', 'Full Stack Developer', FALSE),
    ('Chris Martin', 'chris.martin@email.com', '+1-555-0109', 'Software Architect', FALSE),
    ('Amy Garcia', 'amy.garcia@email.com', '+1-555-0110', 'QA Engineer', FALSE);
