-- EduTrace Test Seed Data

BEGIN;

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

-- 3. Insert Test Users
-- Note: Keycloak User IDs are mock values for local development
INSERT INTO users (
    user_id, keycloak_user_id, username, first_name, last_name, email,
    gender, is_verified, last_login_at, time_zone, role_id
) VALUES
      (
          '11111111-1111-1111-1111-111111111111',
          'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
          'teacher_test', 'John', 'Teacher', 'teacher@example.com',
          'MALE', true, NOW(), 'Asia/Phnom_Penh', 'e1b1e1b1-e1b1-e1b1-e1b1-e1b1e1b1e1b1'
      ),
      (
          '22222222-2222-2222-2222-222222222222',
          'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
          'student_test', 'Jane', 'Student', 'student@example.com',
          'FEMALE', true, NOW(), 'Asia/Phnom_Penh', 'e2b2e2b2-e2b2-e2b2-e2b2-e2b2e2b2e2b2'
      );

-- 4. Insert Subjects
INSERT INTO subjects (subject_id, subject_name, description) VALUES
                                                                 ('33333333-3333-3333-3333-333333333333', 'Java Programming', 'Core Java concepts and syntax'),
                                                                 ('44444444-4444-4444-4444-444444444444', 'Spring Boot', 'Building REST APIs with Spring Boot'),
                                                                 ('55555555-5555-5555-5555-555555555555', 'Database Systems', 'SQL and Relational Database Design');

-- 5. Assign Subjects to Teacher
INSERT INTO subject_details (subject_id, user_id) VALUES
                                                      ('33333333-3333-3333-3333-333333333333', '11111111-1111-1111-1111-111111111111'),
                                                      ('44444444-4444-4444-4444-444444444444', '11111111-1111-1111-1111-111111111111');

-- 6. Insert Assessments
INSERT INTO assessments (
    assessment_id, title, description, max_score, assessment_type, status,
    start_at, due_at, required_daily_minutes, allow_late_submissions,
    created_time_zone, user_id, subject_id
) VALUES
      (
          '66666666-6666-6666-6666-666666666666',
          'Java Basics Quiz', 'Basic syntax and OOP principles', 100, 'PRACTICE', 'IN_PROGRESS',
          NOW(), NOW() + INTERVAL '7 days', 30, true, 'Asia/Phnom_Penh',
          '11111111-1111-1111-1111-111111111111', '33333333-3333-3333-3333-333333333333'
      ),
      (
          '77777777-7777-7777-7777-777777777777',
          'REST API Project', 'Build a simple REST API with Spring Boot', 100, 'ASSIGNMENT', 'SCHEDULED',
          NOW() + INTERVAL '1 day', NOW() + INTERVAL '14 days', 60, false, 'Asia/Phnom_Penh',
          '11111111-1111-1111-1111-111111111111', '44444444-4444-4444-4444-444444444444'
      );

-- 7. Assign Assessment to Classrooms (External IDs)
INSERT INTO assessment_assigns (assessment_assign_id, classroom_id, assessment_id) VALUES
                                                                                       (gen_random_uuid(), '91000000-0000-4000-8000-000000000001', '66666666-6666-6666-6666-666666666666'),
                                                                                       (gen_random_uuid(), '91000000-0000-4000-8000-000000000001', '77777777-7777-7777-7777-777777777777');

-- 8. Insert a Meeting Room
INSERT INTO meeting_rooms (meeting_room_id, title, status, assessment_id) VALUES
    ('88888888-8888-8888-8888-888888888888', 'Java Q&A Session', 'OPENED', '66666666-6666-6666-6666-666666666666');

-- 9. Insert Sample Chat Messages
INSERT INTO chat_messages (chat_message_id, content, meeting_room_id, user_id, created_at) VALUES
                                                                                               (gen_random_uuid(), 'Welcome to the session!', '88888888-8888-8888-8888-888888888888', '11111111-1111-1111-1111-111111111111', NOW() - INTERVAL '5 minutes'),
                                                                                               (gen_random_uuid(), 'Hi teacher, I have a question about OOP.', '88888888-8888-8888-8888-888888888888', '22222222-2222-2222-2222-222222222222', NOW() - INTERVAL '2 minutes');

COMMIT;
