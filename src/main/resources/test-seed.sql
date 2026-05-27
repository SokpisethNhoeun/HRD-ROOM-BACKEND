-- HRDRoom Test Seed Data
-- This script cleans the database and populates it with self-contained test data using REAL Keycloak IDs.

BEGIN;

-- 1. Clean existing data
TRUNCATE TABLE 
    users, 
    roles, 
    subjects, 
    assessments, 
    assessment_resources, 
    assessment_assigns, 
    work_sessions, 
    submissions, 
    submission_resources, 
    grades, 
    meeting_rooms, 
    meeting_participant_sessions, 
    chat_messages, 
    chat_mentions, 
    notifications, 
    user_notifications, 
    calendar_events, 
    reports, 
    user_activity_logs, 
    subject_details 
    CASCADE;

-- 2. Insert Roles
INSERT INTO roles (role_id, role_name, description) VALUES
('e1b1e1b1-e1b1-e1b1-e1b1-e1b1e1b1e1b1', 'teacher', 'Instructor role for classroom owners'),
('e2b2e2b2-e2b2-e2b2-e2b2-e2b2e2b2e2b2', 'student', 'Student role for enrolled learners');

-- 3. Insert Test Users (Using ACTUAL Keycloak IDs from your JWT)
INSERT INTO users (
    user_id, keycloak_user_id, username, first_name, last_name, email, 
    gender, is_verified, last_login_at, time_zone, role_id, classroom_id
) VALUES
(
    '11111111-1111-1111-1111-111111111111', 
    '3c28565f-0ff9-4eab-9387-4f23ff29deba', 
    'teacher_test', 'Yann', 'Teacher', 'teacher@gmail.com', 
    'MALE', true, NOW(), 'Asia/Phnom_Penh', 'e1b1e1b1-e1b1-e1b1-e1b1-e1b1e1b1e1b1', NULL
),
(
    '22222222-2222-2222-2222-222222222222', 
    '8d48f4ab-fa0e-4709-be83-bc01e0189aea', 
    'student_test', 'Student', 'Account', 'student@gmail.com', 
    'MALE', true, NOW(), 'Asia/Phnom_Penh', 'e2b2e2b2-e2b2-e2b2-e2b2-e2b2e2b2e2b2', '17b9bf75-be58-49c1-9a49-4fd5a4199dae'
);

-- 4. Insert Subjects
INSERT INTO subjects (subject_id, subject_name, description) VALUES
('33333333-3333-3333-3333-333333333333', 'Java Programming', 'Core Java concepts and syntax'),
('44444444-4444-4444-4444-444444444444', 'Spring Boot', 'Building REST APIs with Spring Boot');

-- 5. Assign Subjects to Teacher
INSERT INTO subject_details (subject_id, user_id) VALUES
('33333333-3333-3333-3333-333333333333', '11111111-1111-1111-1111-111111111111'),
('44444444-4444-4444-4444-444444444444', '11111111-1111-1111-1111-111111111111');

-- 6. Insert Assessments (Owned by Teacher)
INSERT INTO assessments (
    assessment_id, title, description, grading_rubric, max_score, assessment_type, status, 
    start_at, due_at, required_daily_minutes, allow_late_submissions, 
    created_time_zone, user_id, subject_id
) VALUES
(
    '66666666-6666-6666-6666-666666666666', 
    'Java Basics Quiz', 'Basic syntax and OOP principles', 'Logic:100;', 100, 'PRACTICE', 'IN_PROGRESS',
    NOW() - INTERVAL '1 day', NOW() + INTERVAL '7 days', 30, true, 'Asia/Phnom_Penh',
    '11111111-1111-1111-1111-111111111111', '33333333-3333-3333-3333-333333333333'
);

-- 7. Assign Assessment to Student's ACTUAL Classroom
-- In your JWT, the student is in 17b9bf75-be58-49c1-9a49-4fd5a4199dae
INSERT INTO assessment_assigns (assessment_assign_id, classroom_id, assessment_id) VALUES
(gen_random_uuid(), '17b9bf75-be58-49c1-9a49-4fd5a4199dae', '66666666-6666-6666-6666-666666666666');

-- 8. Insert a Meeting Room
INSERT INTO meeting_rooms (meeting_room_id, title, status, assessment_id) VALUES
('88888888-8888-8888-8888-888888888888', 'Java Q&A Session', 'OPENED', '66666666-6666-6666-6666-666666666666');

COMMIT;
