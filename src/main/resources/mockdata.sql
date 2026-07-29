-- HRD Room product-like demo seed data.
-- Run after schema.sql:
--   psql -U postgres -d hrd_room_db -f src/main/resources/mockdata.sql
--
-- Notes:
-- - classroom_id and academic_year_id are owned by external services in this app.
-- - The first teacher/student keep the real Keycloak IDs from test-seed.sql so
--   existing local JWTs can still resolve to data.

BEGIN;

TRUNCATE TABLE
    report_classrooms,
    chat_mentions,
    chat_messages,
    meeting_participant_sessions,
    user_notifications,
    notifications,
    calendar_events,
    event_categories,
    user_activity_logs,
    work_sessions,
    grades,
    submission_resources,
    submissions,
    assessment_resources,
    assessment_assigns,
    meeting_rooms,
    reports,
    subject_details,
    assessments,
    subjects,
    users,
    roles
    CASCADE;

-- Shared external identifiers used by local sample records.
-- Academic year: 2026 demo year.
-- Classrooms:
--   17b9bf75-be58-49c1-9a49-4fd5a4199dae = Full Stack A, existing local student classroom from test-seed.sql.
--   91000000-0000-4000-8000-000000000002 = Full Stack B.
--   91000000-0000-4000-8000-000000000003 = Mobile Dev A.

INSERT INTO roles (role_id, role_name, description) VALUES
    ('e1b1e1b1-e1b1-e1b1-e1b1-e1b1e1b1e1b1', 'teacher', 'Instructor role for classroom owners'),
    ('e2b2e2b2-e2b2-e2b2-e2b2-e2b2e2b2e2b2', 'student', 'Student role for enrolled learners');

INSERT INTO users (
    user_id, keycloak_user_id, username, first_name, last_name, email,
    gender, dob, address, profile_image, is_verified, last_login_at,
    time_zone, role_id, classroom_id, academic_year_id
) VALUES
    (
        '11111111-1111-1111-1111-111111111111',
        '3c28565f-0ff9-4eab-9387-4f23ff29deba',
        'teacher_test', 'Yann', 'Teacher', 'teacher@gmail.com',
        'MALE', '1993-04-18', 'Phnom Penh, Cambodia',
        'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=256&h=256&fit=crop',
        true, NOW() - INTERVAL '2 hours', 'Asia/Phnom_Penh',
        'e1b1e1b1-e1b1-e1b1-e1b1-e1b1e1b1e1b1',
        NULL, '20260000-0000-4000-8000-000000000001'
    ),
    (
        '11111111-1111-1111-1111-111111111112',
        '3c28565f-0ff9-4eab-9387-4f23ff29debb',
        'teacher_lina', 'Lina', 'Sok', 'lina.sok@example.com',
        'FEMALE', '1991-10-11', 'Siem Reap, Cambodia',
        'https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=256&h=256&fit=crop',
        true, NOW() - INTERVAL '1 day', 'Asia/Phnom_Penh',
        'e1b1e1b1-e1b1-e1b1-e1b1-e1b1e1b1e1b1',
        NULL, '20260000-0000-4000-8000-000000000001'
    ),
    (
        '22222222-2222-2222-2222-222222222222',
        '8d48f4ab-fa0e-4709-be83-bc01e0189aea',
        'student_test', 'Student', 'Account', 'student@gmail.com',
        'MALE', '2002-06-09', 'Phnom Penh, Cambodia',
        'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=256&h=256&fit=crop',
        true, NOW() - INTERVAL '3 hours', 'Asia/Phnom_Penh',
        'e2b2e2b2-e2b2-e2b2-e2b2-e2b2e2b2e2b2',
        '17b9bf75-be58-49c1-9a49-4fd5a4199dae', '20260000-0000-4000-8000-000000000001'
    );

WITH student_seed(idx, first_name, last_name, gender, classroom_id) AS (
    VALUES
        (2,  'Sokha',   'Chan',      'FEMALE', '17b9bf75-be58-49c1-9a49-4fd5a4199dae'::uuid),
        (3,  'Dara',    'Kim',       'MALE',   '17b9bf75-be58-49c1-9a49-4fd5a4199dae'::uuid),
        (4,  'Sreyneang','Heng',     'FEMALE', '17b9bf75-be58-49c1-9a49-4fd5a4199dae'::uuid),
        (5,  'Vicheka', 'Long',      'MALE',   '17b9bf75-be58-49c1-9a49-4fd5a4199dae'::uuid),
        (6,  'Rothana', 'Mao',       'MALE',   '17b9bf75-be58-49c1-9a49-4fd5a4199dae'::uuid),
        (7,  'Kanika',  'Phan',      'FEMALE', '17b9bf75-be58-49c1-9a49-4fd5a4199dae'::uuid),
        (8,  'Borey',   'Sorn',      'MALE',   '17b9bf75-be58-49c1-9a49-4fd5a4199dae'::uuid),
        (9,  'Sophea',  'Touch',     'FEMALE', '17b9bf75-be58-49c1-9a49-4fd5a4199dae'::uuid),
        (10, 'Piseth',  'Vann',      'MALE',   '17b9bf75-be58-49c1-9a49-4fd5a4199dae'::uuid),
        (11, 'Malis',   'Yin',       'FEMALE', '17b9bf75-be58-49c1-9a49-4fd5a4199dae'::uuid),
        (12, 'Nita',    'Chea',      'FEMALE', '17b9bf75-be58-49c1-9a49-4fd5a4199dae'::uuid),
        (13, 'Visal',   'Pov',       'MALE',   '91000000-0000-4000-8000-000000000002'::uuid),
        (14, 'Leakena', 'Hem',       'FEMALE', '91000000-0000-4000-8000-000000000002'::uuid),
        (15, 'Sovann',  'Ly',        'MALE',   '91000000-0000-4000-8000-000000000002'::uuid),
        (16, 'Rachana', 'Meas',      'FEMALE', '91000000-0000-4000-8000-000000000002'::uuid),
        (17, 'Samnang', 'Nou',       'MALE',   '91000000-0000-4000-8000-000000000002'::uuid),
        (18, 'Sopheak', 'Ouk',       'MALE',   '91000000-0000-4000-8000-000000000002'::uuid),
        (19, 'Dalin',   'Ros',       'FEMALE', '91000000-0000-4000-8000-000000000002'::uuid),
        (20, 'Sokun',   'Sim',       'MALE',   '91000000-0000-4000-8000-000000000002'::uuid),
        (21, 'Thida',   'Sun',       'FEMALE', '91000000-0000-4000-8000-000000000002'::uuid),
        (22, 'Vireak',  'Tek',       'MALE',   '91000000-0000-4000-8000-000000000002'::uuid),
        (23, 'Chenda',  'Um',        'FEMALE', '91000000-0000-4000-8000-000000000002'::uuid),
        (24, 'Rithy',   'Yos',       'MALE',   '91000000-0000-4000-8000-000000000002'::uuid),
        (25, 'Monika',  'Aun',       'FEMALE', '91000000-0000-4000-8000-000000000003'::uuid),
        (26, 'Phearun', 'Bun',       'MALE',   '91000000-0000-4000-8000-000000000003'::uuid),
        (27, 'Sina',    'Chhim',     'FEMALE', '91000000-0000-4000-8000-000000000003'::uuid),
        (28, 'Kosal',   'Dy',        'MALE',   '91000000-0000-4000-8000-000000000003'::uuid),
        (29, 'Sreypov', 'Em',        'FEMALE', '91000000-0000-4000-8000-000000000003'::uuid),
        (30, 'Panha',   'Keo',       'MALE',   '91000000-0000-4000-8000-000000000003'::uuid),
        (31, 'Sovichea','Lim',       'MALE',   '91000000-0000-4000-8000-000000000003'::uuid),
        (32, 'Nary',    'Neang',     'FEMALE', '91000000-0000-4000-8000-000000000003'::uuid),
        (33, 'Makara',  'Pich',      'MALE',   '91000000-0000-4000-8000-000000000003'::uuid),
        (34, 'Sreymom', 'Rin',       'FEMALE', '91000000-0000-4000-8000-000000000003'::uuid),
        (35, 'Theara',  'San',       'MALE',   '91000000-0000-4000-8000-000000000003'::uuid),
        (36, 'Chantha', 'Ty',        'FEMALE', '91000000-0000-4000-8000-000000000003'::uuid)
)
INSERT INTO users (
    user_id, keycloak_user_id, username, first_name, last_name, email,
    gender, dob, address, profile_image, is_verified, last_login_at,
    time_zone, role_id, classroom_id, academic_year_id
)
SELECT
    ('22222222-2222-4000-8000-' || lpad(idx::text, 12, '0'))::uuid,
    ('8d48f4ab-fa0e-4709-be83-' || lpad(idx::text, 12, '0'))::uuid,
    'student' || lpad(idx::text, 2, '0'),
    first_name,
    last_name,
    lower(first_name || '.' || last_name || idx || '@example.com'),
    gender::gender_enum,
    DATE '2001-01-01' + (idx * INTERVAL '37 days'),
    CASE
        WHEN classroom_id = '91000000-0000-4000-8000-000000000003'::uuid THEN 'Battambang, Cambodia'
        ELSE 'Phnom Penh, Cambodia'
    END,
    'https://api.dicebear.com/7.x/initials/png?seed=' || first_name || '%20' || last_name,
    true,
    NOW() - (idx || ' hours')::interval,
    'Asia/Phnom_Penh',
    'e2b2e2b2-e2b2-e2b2-e2b2-e2b2e2b2e2b2',
    classroom_id,
    '20260000-0000-4000-8000-000000000001'
FROM student_seed;

INSERT INTO subjects (subject_id, subject_name, description) VALUES
    ('33333333-3333-3333-3333-333333333333', 'Java Programming', 'Core Java syntax, collections, streams, and OOP design'),
    ('44444444-4444-4444-4444-444444444444', 'Spring Boot', 'REST APIs, validation, security, testing, and deployment'),
    ('55555555-5555-5555-5555-555555555555', 'Database Systems', 'PostgreSQL schema design, SQL analytics, and indexing'),
    ('55555555-5555-3333-3333-333333333001', 'Android Development', 'Kotlin, Jetpack Compose, app architecture, and networking'),
    ('55555555-5555-3333-3333-333333333002', 'Web Frontend', 'React, Next.js, state management, and accessibility'),
    ('55555555-5555-3333-3333-333333333003', 'DevOps Foundations', 'Docker, CI/CD, observability, and release workflows'),
    ('55555555-5555-3333-3333-333333333004', 'Software Testing', 'Unit, integration, API, and UI testing practices'),
    ('55555555-5555-3333-3333-333333333005', 'Capstone Project', 'Team-based product delivery and technical presentation');

INSERT INTO subject_details (subject_id, user_id)
SELECT subject_id, '11111111-1111-1111-1111-111111111111'::uuid
FROM subjects
WHERE subject_id <> '55555555-5555-3333-3333-333333333003'::uuid;

INSERT INTO subject_details (subject_id, user_id) VALUES
    ('55555555-5555-3333-3333-333333333003', '11111111-1111-1111-1111-111111111112'),
    ('55555555-5555-3333-3333-333333333004', '11111111-1111-1111-1111-111111111112');

WITH assessment_seed(n, title, subject_id, assessment_type, status, max_score, required_daily_minutes, allow_late, start_days, due_days) AS (
    VALUES
        (1,  'Java Collections Sprint',              '33333333-3333-3333-3333-333333333333'::uuid, 'PRACTICE',     'IN_PROGRESS', 100, 45, true,  -6,  2),
        (2,  'Spring Boot REST API Build',           '44444444-4444-4444-4444-444444444444'::uuid, 'ASSIGNMENT',   'IN_PROGRESS', 100, 60, true,  -5,  3),
        (3,  'PostgreSQL Query Clinic',              '55555555-5555-5555-5555-555555555555'::uuid, 'HOMEWORK',     'IN_PROGRESS', 100, 40, false, -4,  1),
        (4,  'Compose Profile Screen',               '55555555-5555-3333-3333-333333333001'::uuid, 'MINI_PROJECT', 'IN_PROGRESS', 100, 75, true,  -3,  5),
        (5,  'Next.js Server Action Review',         '55555555-5555-3333-3333-333333333002'::uuid, 'PRACTICE',     'IN_PROGRESS', 100, 35, true,  -2,  4),
        (6,  'API Validation Lab',                   '55555555-5555-3333-3333-333333333004'::uuid, 'HOMEWORK',     'IN_PROGRESS', 100, 30, false, -8, -1),
        (7,  'Capstone Milestone 1',                 '55555555-5555-3333-3333-333333333005'::uuid, 'MINI_PROJECT', 'IN_PROGRESS', 100, 90, true,  -7,  6),
        (8,  'Authentication Flow Exercise',         '44444444-4444-4444-4444-444444444444'::uuid, 'ASSIGNMENT',   'IN_PROGRESS', 100, 55, true,  -9, -2),
        (9,  'SQL Normalization Quiz',               '55555555-5555-5555-5555-555555555555'::uuid, 'PRACTICE',     'CLOSED',      100, 25, false, -26, -18),
        (10, 'Kotlin Coroutines Homework',           '55555555-5555-3333-3333-333333333001'::uuid, 'HOMEWORK',     'CLOSED',      100, 40, true,  -24, -16),
        (11, 'React Component Refactor',             '55555555-5555-3333-3333-333333333002'::uuid, 'ASSIGNMENT',   'CLOSED',      100, 45, true,  -22, -12),
        (12, 'JUnit and Mockito Practice',           '55555555-5555-3333-3333-333333333004'::uuid, 'PRACTICE',     'CLOSED',      100, 30, false, -19, -9),
        (13, 'Docker Compose Deployment Plan',       '55555555-5555-3333-3333-333333333003'::uuid, 'ASSIGNMENT',   'SCHEDULED',   100, 50, true,   1,  12),
        (14, 'Database Indexing Case Study',         '55555555-5555-5555-5555-555555555555'::uuid, 'HOMEWORK',     'SCHEDULED',   100, 45, true,   2,  11),
        (15, 'Android Offline Sync Design',          '55555555-5555-3333-3333-333333333001'::uuid, 'MINI_PROJECT', 'SCHEDULED',   100, 80, true,   4,  18),
        (16, 'Capstone Milestone 2 Planning',        '55555555-5555-3333-3333-333333333005'::uuid, 'MINI_PROJECT', 'NOT_YET',     100, 90, true,   8,  24),
        (17, 'Security Review Checklist',            '44444444-4444-4444-4444-444444444444'::uuid, 'ASSIGNMENT',   'NOT_YET',     100, 50, false, 10,  23),
        (18, 'Final Demo Presentation Outline',      '55555555-5555-3333-3333-333333333005'::uuid, 'ASSIGNMENT',   'NOT_YET',     100, 60, true,  15,  31)
)
INSERT INTO assessments (
    assessment_id, title, description, grading_rubric, max_score, assessment_type, status,
    start_at, due_at, required_daily_minutes, allow_late_submissions,
    created_time_zone, created_at, updated_at, user_id, subject_id
)
SELECT
    ('60000000-0000-4000-8000-' || lpad(n::text, 12, '0'))::uuid,
    title,
    'Production-style classroom task with rubric, resources, submissions, grading, and progress tracking.',
    'Correctness:40; Code quality:25; Communication:20; Timeliness:15;',
    max_score,
    assessment_type::assessment_type_enum,
    status::assessment_status_enum,
    NOW() + (start_days || ' days')::interval,
    NOW() + (due_days || ' days')::interval,
    required_daily_minutes,
    allow_late,
    'Asia/Phnom_Penh',
    NOW() + ((start_days - 2) || ' days')::interval,
    NOW() + ((start_days - 1) || ' days')::interval,
    CASE WHEN subject_id = '55555555-5555-3333-3333-333333333003'::uuid
         THEN '11111111-1111-1111-1111-111111111112'::uuid
         ELSE '11111111-1111-1111-1111-111111111111'::uuid
    END,
    subject_id
FROM assessment_seed;

WITH numbered AS (
    SELECT assessment_id, row_number() OVER (ORDER BY created_at, assessment_id) AS n
    FROM assessments
),
classes(class_idx, classroom_id) AS (
    VALUES
        (1, '17b9bf75-be58-49c1-9a49-4fd5a4199dae'::uuid),
        (2, '91000000-0000-4000-8000-000000000002'::uuid),
        (3, '91000000-0000-4000-8000-000000000003'::uuid)
)
INSERT INTO assessment_assigns (assessment_assign_id, classroom_id, assessment_id, assigned_at)
SELECT
    gen_random_uuid(),
    c.classroom_id,
    n.assessment_id,
    NOW() - ((20 - n.n) || ' days')::interval
FROM numbered n
JOIN classes c
  ON c.class_idx = 1
  OR (c.class_idx = 2 AND n.n % 2 = 0)
  OR (c.class_idx = 3 AND n.n % 3 = 0);

INSERT INTO assessment_resources (
    assessment_resource_id, file_name, resources_url, mime_type, file_size_bytes,
    resource_type, assessment_id
)
SELECT
    gen_random_uuid(),
    lower(replace(a.title, ' ', '-')) || '-brief',
    'https://example.com/resources/' || a.assessment_id || '/brief',
    'text/html',
    0,
    'LINK'::resource_type_enum,
    a.assessment_id
FROM assessments a;

INSERT INTO assessment_resources (
    assessment_resource_id, file_name, resources_url, mime_type, file_size_bytes,
    resource_type, assessment_id
)
SELECT
    gen_random_uuid(),
    lower(replace(a.title, ' ', '-')) || '.pdf',
    'https://example.com/resources/' || a.assessment_id || '/worksheet.pdf',
    'application/pdf',
    512000 + (row_number() OVER (ORDER BY a.assessment_id) * 2048),
    'FILE'::resource_type_enum,
    a.assessment_id
FROM assessments a;

-- Remove every second generated PDF to keep a realistic mix of link-only and file-backed assessments.
DELETE FROM assessment_resources ar
USING (
    SELECT assessment_resource_id, row_number() OVER (ORDER BY assessment_resource_id) AS rn
    FROM assessment_resources
    WHERE mime_type = 'application/pdf'
) x
WHERE ar.assessment_resource_id = x.assessment_resource_id
  AND x.rn % 2 = 0;

WITH assigned_student_tasks AS (
    SELECT
        a.assessment_id,
        a.due_at,
        u.user_id,
        u.username,
        row_number() OVER (ORDER BY a.assessment_id, u.user_id) AS rn
    FROM assessments a
    JOIN assessment_assigns aa ON aa.assessment_id = a.assessment_id
    JOIN users u ON u.classroom_id = aa.classroom_id
    JOIN roles r ON r.role_id = u.role_id AND lower(r.role_name) = 'student'
    WHERE a.status IN ('IN_PROGRESS', 'CLOSED')
),
submittable AS (
    SELECT *
    FROM assigned_student_tasks
    WHERE rn % 5 <> 0
),
prepared AS (
    SELECT
        ('70000000-0000-4000-8000-' || lpad(row_number() OVER (ORDER BY assessment_id, user_id)::text, 12, '0'))::uuid AS submission_id,
        assessment_id,
        user_id,
        username,
        rn,
        CASE WHEN rn % 6 = 0 THEN due_at + INTERVAL '9 hours'
             ELSE due_at - ((rn % 48 + 1) || ' hours')::interval
        END AS submitted_at
    FROM submittable
)
INSERT INTO submissions (
    submission_id, status, is_resubmission, submitted_at, student_notes,
    updated_at, user_id, assessment_id
)
SELECT
    submission_id,
    CASE
        WHEN submitted_at > (SELECT due_at FROM assessments a WHERE a.assessment_id = prepared.assessment_id) THEN 'LATE'::submission_status_enum
        WHEN rn % 8 = 0 THEN 'RESUBMITTED'::submission_status_enum
        WHEN rn % 7 = 0 THEN 'SUBMITTED'::submission_status_enum
        ELSE 'GRADED'::submission_status_enum
    END,
    rn % 8 = 0,
    submitted_at,
    CASE
        WHEN rn % 6 = 0 THEN 'Submitted after deadline with explanation and updated repository link.'
        WHEN rn % 8 = 0 THEN 'Resubmitted after teacher feedback.'
        ELSE 'Completed work and attached final evidence.'
    END,
    submitted_at + INTERVAL '15 minutes',
    user_id,
    assessment_id
FROM prepared;

WITH graded AS (
    SELECT
        s.submission_id,
        s.submitted_at,
        s.status,
        u.username,
        row_number() OVER (ORDER BY s.submitted_at, s.submission_id) AS rn
    FROM submissions s
    JOIN users u ON u.user_id = s.user_id
    WHERE s.status IN ('GRADED', 'LATE', 'RESUBMITTED')
)
INSERT INTO grades (grade_id, score, feedback, graded_at, submission_id, user_id)
SELECT
    gen_random_uuid(),
    CASE
        WHEN username IN ('student06', 'student12', 'student18', 'student24', 'student30') THEN 34 + (rn % 13)
        WHEN status = 'LATE' THEN 54 + (rn % 26)
        WHEN rn % 11 = 0 THEN 58 + (rn % 12)
        ELSE 72 + (rn % 27)
    END::numeric(5,2),
    CASE
        WHEN username IN ('student06', 'student12', 'student18', 'student24', 'student30') THEN 'Needs stronger fundamentals and more consistent daily progress.'
        WHEN status = 'LATE' THEN 'Good recovery, but late submission affected the final score.'
        ELSE 'Clear solution with practical implementation details.'
    END,
    submitted_at + INTERVAL '1 day',
    submission_id,
    '11111111-1111-1111-1111-111111111111'::uuid
FROM graded;

INSERT INTO submission_resources (
    submission_resource_id, file_name, resource_url, mime_type, file_size_bytes,
    uploaded_at, resource_type, submission_id
)
SELECT
    gen_random_uuid(),
    'submission-' || row_number() OVER (ORDER BY s.submitted_at, s.submission_id) || '.zip',
    'https://example.com/submissions/' || s.submission_id || '/source.zip',
    'application/zip',
    1048576 + (row_number() OVER (ORDER BY s.submitted_at, s.submission_id) * 4096),
    s.submitted_at,
    'FILE'::resource_type_enum,
    s.submission_id
FROM submissions s;

DELETE FROM submission_resources sr
USING (
    SELECT submission_resource_id, row_number() OVER (ORDER BY submission_resource_id) AS rn
    FROM submission_resources
) x
WHERE sr.submission_resource_id = x.submission_resource_id
  AND x.rn % 3 = 0;

WITH session_source AS (
    SELECT
        s.submission_id,
        s.user_id,
        s.assessment_id,
        s.submitted_at,
        row_number() OVER (ORDER BY s.submitted_at, s.submission_id) AS rn
    FROM submissions s
)
INSERT INTO work_sessions (work_session_id, started_at, ended_at, user_id, assessment_id, submission_id)
SELECT
    gen_random_uuid(),
    submitted_at - ((45 + rn % 120) || ' minutes')::interval,
    submitted_at - ((rn % 25) || ' minutes')::interval,
    user_id,
    assessment_id,
    submission_id
FROM session_source
UNION ALL
SELECT
    gen_random_uuid(),
    submitted_at - INTERVAL '2 days' - ((30 + rn % 90) || ' minutes')::interval,
    submitted_at - INTERVAL '2 days',
    user_id,
    assessment_id,
    submission_id
FROM session_source
WHERE rn % 2 = 0;

WITH meeting_assessments AS (
    SELECT assessment_id, title, row_number() OVER (ORDER BY created_at DESC, assessment_id) AS rn
    FROM assessments
    WHERE status = 'IN_PROGRESS'
    LIMIT 8
)
INSERT INTO meeting_rooms (meeting_room_id, title, status, closed_at, assessment_id)
SELECT
    ('80000000-0000-4000-8000-' || lpad(rn::text, 12, '0'))::uuid,
    title || ' Live Room',
    CASE WHEN rn <= 5 THEN 'OPENED' ELSE 'CLOSED' END::meeting_status_enum,
    CASE WHEN rn <= 5 THEN NULL ELSE NOW() - INTERVAL '1 day' END,
    assessment_id
FROM meeting_assessments;

WITH room_users AS (
    SELECT
        mr.meeting_room_id,
        u.user_id,
        row_number() OVER (PARTITION BY mr.meeting_room_id ORDER BY u.user_id) AS rn
    FROM meeting_rooms mr
    JOIN assessment_assigns aa ON aa.assessment_id = mr.assessment_id
    JOIN users u ON u.classroom_id = aa.classroom_id
    JOIN roles r ON r.role_id = u.role_id AND lower(r.role_name) = 'student'
    WHERE mr.status = 'OPENED'
)
INSERT INTO meeting_participant_sessions (
    meeting_participant_session_id, joined_at, left_at, peer_id, meeting_room_id, user_id
)
SELECT
    gen_random_uuid(),
    NOW() - ((rn * 7) || ' minutes')::interval,
    CASE WHEN rn <= 4 THEN NULL ELSE NOW() - ((rn * 3) || ' minutes')::interval END,
    CASE WHEN rn <= 4 THEN 'peer-' || meeting_room_id || '-' || rn ELSE NULL END,
    meeting_room_id,
    user_id
FROM room_users
WHERE rn <= 10
UNION ALL
SELECT
    gen_random_uuid(),
    NOW() - INTERVAL '35 minutes',
    NULL,
    'teacher-peer-' || mr.meeting_room_id,
    mr.meeting_room_id,
    '11111111-1111-1111-1111-111111111111'::uuid
FROM meeting_rooms mr
WHERE mr.status = 'OPENED';

WITH room_messages AS (
    SELECT
        mr.meeting_room_id,
        v.msg_no,
        CASE WHEN v.msg_no IN (1, 3) THEN '11111111-1111-1111-1111-111111111111'::uuid
             ELSE COALESCE((
                 SELECT u.user_id
                 FROM assessment_assigns aa
                 JOIN users u ON u.classroom_id = aa.classroom_id
                 JOIN roles r ON r.role_id = u.role_id AND lower(r.role_name) = 'student'
                 WHERE aa.assessment_id = mr.assessment_id
                 ORDER BY u.user_id
                 OFFSET v.msg_no LIMIT 1
             ), '22222222-2222-2222-2222-222222222222'::uuid)
        END AS user_id,
        CASE v.msg_no
            WHEN 1 THEN 'Welcome everyone. Share blockers early and keep your camera ready for code review.'
            WHEN 2 THEN 'I pushed my repository and need feedback on the service layer.'
            WHEN 3 THEN '@Student Account please explain your API validation approach.'
            ELSE 'The dashboard query is working after I fixed my classroom ID.'
        END AS content
    FROM meeting_rooms mr
    CROSS JOIN (VALUES (1), (2), (3), (4)) AS v(msg_no)
    WHERE mr.status = 'OPENED'
)
INSERT INTO chat_messages (chat_message_id, content, created_at, meeting_room_id, user_id)
SELECT
    gen_random_uuid(),
    content,
    NOW() - ((20 - msg_no) || ' minutes')::interval,
    meeting_room_id,
    user_id
FROM room_messages;

INSERT INTO chat_mentions (chat_mention_id, mention_at, chat_message_id, user_id)
SELECT gen_random_uuid(), cm.created_at, cm.chat_message_id, '22222222-2222-2222-2222-222222222222'::uuid
FROM chat_messages cm
WHERE cm.content LIKE '@Student Account%'
LIMIT 5;

INSERT INTO event_categories (category_id, name, color_code, user_id) VALUES
    ('a1000000-0000-4000-8000-000000000001', 'Teaching', '#16A34A', '11111111-1111-1111-1111-111111111111'),
    ('a1000000-0000-4000-8000-000000000002', 'Grading', '#F59E0B', '11111111-1111-1111-1111-111111111111'),
    ('a1000000-0000-4000-8000-000000000003', 'Meetings', '#2563EB', '11111111-1111-1111-1111-111111111111'),
    ('a1000000-0000-4000-8000-000000000004', 'Study', '#16A34A', '22222222-2222-2222-2222-222222222222'),
    ('a1000000-0000-4000-8000-000000000005', 'Deadline', '#DC2626', '22222222-2222-2222-2222-222222222222'),
    ('a1000000-0000-4000-8000-000000000006', 'Live Class', '#7C3AED', '22222222-2222-2222-2222-222222222222');

INSERT INTO calendar_events (
    calendar_event_id, title, description, start_at, end_at, user_id, assessment_id, category_id
)
SELECT
    gen_random_uuid(),
    a.title || ' deadline',
    'Assessment deadline and review window.',
    a.due_at - INTERVAL '1 hour',
    a.due_at,
    '11111111-1111-1111-1111-111111111111'::uuid,
    a.assessment_id,
    'a1000000-0000-4000-8000-000000000002'::uuid
FROM assessments a
WHERE a.user_id = '11111111-1111-1111-1111-111111111111'::uuid
LIMIT 10;

INSERT INTO calendar_events (
    calendar_event_id, title, description, start_at, end_at, user_id, assessment_id, category_id
)
SELECT
    gen_random_uuid(),
    a.title || ' study block',
    'Focused preparation block for assigned task.',
    a.due_at - INTERVAL '2 days',
    a.due_at - INTERVAL '2 days' + INTERVAL '90 minutes',
    '22222222-2222-2222-2222-222222222222'::uuid,
    a.assessment_id,
    'a1000000-0000-4000-8000-000000000004'::uuid
FROM assessments a
JOIN assessment_assigns aa ON aa.assessment_id = a.assessment_id
WHERE aa.classroom_id = '17b9bf75-be58-49c1-9a49-4fd5a4199dae'::uuid
LIMIT 10;

WITH notification_seed(n, title, content, type) AS (
    VALUES
        (1, 'New assessment assigned', 'Spring Boot REST API Build is now available.', 'ASSESSMENT_ASSIGNED'),
        (2, 'Deadline approaching', 'Java Collections Sprint is due soon.', 'ASSESSMENT_DUE'),
        (3, 'Submission graded', 'Your latest submission has feedback.', 'SUBMISSION_GRADED'),
        (4, 'Meeting started', 'A live room is open for today''s task.', 'MEETING_STARTED'),
        (5, 'You were mentioned', 'A teacher mentioned you in meeting chat.', 'MENTION'),
        (6, 'Submission received', 'A student submitted work for grading.', 'SUBMISSION_RECEIVED')
)
INSERT INTO notifications (notification_id, title, content, type, created_at)
SELECT
    ('b1000000-0000-4000-8000-' || lpad(n::text, 12, '0'))::uuid,
    title,
    content,
    type::notification_type_enum,
    NOW() - (n || ' hours')::interval
FROM notification_seed;

INSERT INTO user_notifications (user_notification_id, is_read, read_at, user_id, notification_id, created_at)
SELECT
    gen_random_uuid(),
    (row_number() OVER (ORDER BY u.user_id, n.notification_id) % 3 = 0),
    CASE WHEN row_number() OVER (ORDER BY u.user_id, n.notification_id) % 3 = 0 THEN NOW() - INTERVAL '30 minutes' ELSE NULL END,
    u.user_id,
    n.notification_id,
    n.created_at
FROM users u
CROSS JOIN notifications n
WHERE u.user_id IN (
    '11111111-1111-1111-1111-111111111111'::uuid,
    '22222222-2222-2222-2222-222222222222'::uuid,
    '22222222-2222-4000-8000-000000000006'::uuid,
    '22222222-2222-4000-8000-000000000012'::uuid
);

WITH log_source AS (
    SELECT u.user_id, gs AS n
    FROM users u
    CROSS JOIN generate_series(1, 5) gs
    WHERE u.user_id IN (
        '22222222-2222-2222-2222-222222222222'::uuid,
        '22222222-2222-4000-8000-000000000006'::uuid,
        '22222222-2222-4000-8000-000000000012'::uuid,
        '22222222-2222-4000-8000-000000000018'::uuid,
        '11111111-1111-1111-1111-111111111111'::uuid
    )
)
INSERT INTO user_activity_logs (user_activity_log_id, action_type, metadata, created_at, user_id)
SELECT
    gen_random_uuid(),
    CASE n
        WHEN 1 THEN 'START_ASSESSMENT_SESSION'
        WHEN 2 THEN 'END_ASSESSMENT_SESSION'
        WHEN 3 THEN 'SUBMIT_ASSESSMENT'
        WHEN 4 THEN 'JOIN_MEETING'
        ELSE 'LEAVE_MEETING'
    END::activity_action_type_enum,
    jsonb_build_object('message', CASE n
        WHEN 1 THEN 'Started focused work session'
        WHEN 2 THEN 'Finished focused work session'
        WHEN 3 THEN 'Submitted assessment work'
        WHEN 4 THEN 'Joined live support meeting'
        ELSE 'Left live support meeting'
    END),
    NOW() - ((n * 9) || ' hours')::interval,
    user_id
FROM log_source;

INSERT INTO reports (
    report_id, title, report_type, report_data, start_date, end_date,
    generated_at, user_id, assessment_id
) VALUES
    (
        'c1000000-0000-4000-8000-000000000001',
        'Full Stack A Weekly Performance',
        'CLASS',
        jsonb_build_object(
            'reportType', 'CLASS_BASED',
            'reportTitle', 'Full Stack A Weekly Performance',
            'viewingLabel', 'Class Overview',
            'period', 'This Week',
            'classroom', jsonb_build_object('classroomId', '17b9bf75-be58-49c1-9a49-4fd5a4199dae', 'className', 'Full Stack A', 'classroomAbbre', 'FSA'),
            'summary', jsonb_build_object('totalStudents', 12, 'totalSubmitted', 84, 'totalSubmissionRate', 82, 'averageScore', 76, 'onTime', 67, 'late', 17, 'missing', 18),
            'submission', jsonb_build_object('title', 'Submission', 'onTime', 67, 'late', 17, 'missing', 18),
            'scoreDistribution', jsonb_build_object('title', 'Score Distribution', 'xLabel', 'Score Range', 'yLabel', 'Students', 'data', jsonb_build_array(
                jsonb_build_object('range', '0-49', 'count', 2),
                jsonb_build_object('range', '50-69', 'count', 4),
                jsonb_build_object('range', '70-84', 'count', 14),
                jsonb_build_object('range', '85-100', 'count', 16)
            )),
            'students', jsonb_build_object('title', 'Students in this Class', 'total', 12, 'data', jsonb_build_array(
                jsonb_build_object('studentId', '22222222-2222-2222-2222-222222222222', 'fullName', 'Student Account', 'classroomAbbre', 'FSA', 'gender', 'MALE', 'email', 'student@gmail.com', 'averageScore', 78, 'status', 'ON_TRACK', 'submissionStatus', 'GRADED'),
                jsonb_build_object('studentId', '22222222-2222-4000-8000-000000000006', 'fullName', 'Rothana Mao', 'classroomAbbre', 'FSA', 'gender', 'MALE', 'email', 'rothana.mao6@example.com', 'averageScore', 42, 'status', 'AT_RISK', 'submissionStatus', 'LATE')
            )),
            'selectedSubjectIds', jsonb_build_array('33333333-3333-3333-3333-333333333333', '44444444-4444-4444-4444-444444444444')
        ),
        NOW() - INTERVAL '7 days',
        NOW(),
        NOW() - INTERVAL '1 hour',
        '11111111-1111-1111-1111-111111111111',
        NULL
    ),
    (
        'c1000000-0000-4000-8000-000000000002',
        'Spring Boot REST API Build Report',
        'ASSESSMENT',
        jsonb_build_object(
            'reportType', 'TASK_BASED',
            'reportTitle', 'Spring Boot REST API Build Report',
            'viewingLabel', 'Assessment Performance',
            'period', 'Current Sprint',
            'classroom', jsonb_build_object('classroomId', '17b9bf75-be58-49c1-9a49-4fd5a4199dae', 'className', 'Full Stack A', 'classroomAbbre', 'FSA'),
            'summary', jsonb_build_object('totalStudents', 12, 'totalSubmitted', 10, 'totalSubmissionRate', 83, 'averageScore', 79, 'onTime', 8, 'late', 2, 'missing', 2),
            'topPerformers', jsonb_build_object('data', jsonb_build_array(
                jsonb_build_object('fullName', 'Sokha Chan', 'averageScore', 96),
                jsonb_build_object('fullName', 'Dara Kim', 'averageScore', 91)
            )),
            'atRiskStudents', jsonb_build_object('data', jsonb_build_array(
                jsonb_build_object('fullName', 'Rothana Mao', 'averageScore', 41, 'status', 'AT_RISK')
            )),
            'scoreDistribution', jsonb_build_object('title', 'Score Distribution', 'xLabel', 'Score Range', 'yLabel', 'Students', 'data', jsonb_build_array(
                jsonb_build_object('range', '0-49', 'count', 1),
                jsonb_build_object('range', '50-69', 'count', 2),
                jsonb_build_object('range', '70-84', 'count', 4),
                jsonb_build_object('range', '85-100', 'count', 3)
            ))
        ),
        NOW() - INTERVAL '10 days',
        NOW() + INTERVAL '3 days',
        NOW() - INTERVAL '30 minutes',
        '11111111-1111-1111-1111-111111111111',
        '60000000-0000-4000-8000-000000000002'
    );

DO $$
BEGIN
    IF to_regclass('public.report_subjects') IS NOT NULL THEN
        INSERT INTO report_subjects (report_id, subject_id) VALUES
            ('c1000000-0000-4000-8000-000000000001', '33333333-3333-3333-3333-333333333333'),
            ('c1000000-0000-4000-8000-000000000001', '44444444-4444-4444-4444-444444444444'),
            ('c1000000-0000-4000-8000-000000000002', '44444444-4444-4444-4444-444444444444');
    END IF;
END $$;

INSERT INTO report_classrooms (report_id, classroom_id) VALUES
    ('c1000000-0000-4000-8000-000000000001', '17b9bf75-be58-49c1-9a49-4fd5a4199dae'),
    ('c1000000-0000-4000-8000-000000000002', '17b9bf75-be58-49c1-9a49-4fd5a4199dae');

COMMIT;
