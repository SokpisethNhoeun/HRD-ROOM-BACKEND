\set ON_ERROR_STOP on

-- Production-like local data refresh.
-- This script deletes only the deterministic demo rows it owns, then inserts
-- directly into the real application tables. It does not create seed tables.

BEGIN;

DO $$
DECLARE
    teacher_id UUID;
    teacher_role_id UUID;
    student_role_id UUID;
    java_subject_id UUID;
    web_subject_id UUID;
    database_subject_id UUID;
    spring_subject_id UUID;
    pp_class_id UUID := '17b9bf75-be58-49c1-9a49-4fd5a4199dae';
    sr_class_id UUID := '61dc18eb-f3c4-48b1-99d6-c0978146f367';
    remote_class_id UUID := '91000000-0000-4000-8000-000000000003';
    rest_assessment_id UUID := '81000000-0000-4000-8000-000000000201';
    capstone_assessment_id UUID := '81000000-0000-4000-8000-000000000202';
    database_assessment_id UUID := '81000000-0000-4000-8000-000000000203';
    web_assessment_id UUID := '81000000-0000-4000-8000-000000000204';
    archived_assessment_id UUID := '81000000-0000-4000-8000-000000000205';
    has_report_classroom_column BOOLEAN;
BEGIN
    INSERT INTO roles (role_name, description)
    SELECT 'teacher', 'Instructor role for classroom owners'
    WHERE NOT EXISTS (SELECT 1 FROM roles WHERE lower(role_name) = 'teacher');

    INSERT INTO roles (role_name, description)
    SELECT 'student', 'Student role for enrolled learners'
    WHERE NOT EXISTS (SELECT 1 FROM roles WHERE lower(role_name) = 'student');

    SELECT role_id INTO teacher_role_id
    FROM roles
    WHERE lower(role_name) IN ('teacher', 'instructor')
    ORDER BY CASE WHEN lower(role_name) = 'teacher' THEN 0 ELSE 1 END
    LIMIT 1;

    SELECT role_id INTO student_role_id
    FROM roles
    WHERE lower(role_name) = 'student'
    LIMIT 1;

    SELECT user_id INTO teacher_id
    FROM users
    WHERE lower(email) = 'ahboy5518@gmail.com'
    LIMIT 1;

    IF teacher_id IS NULL THEN
        RAISE EXCEPTION 'Cannot seed production-like data because user ahboy5518@gmail.com is missing from users.';
    END IF;

    UPDATE users
    SET role_id = teacher_role_id,
        is_deleted = false,
        time_zone = COALESCE(time_zone, 'Asia/Phnom_Penh'),
        updated_at = current_timestamp
    WHERE user_id = teacher_id;

    SELECT subject_id INTO java_subject_id FROM subjects WHERE lower(subject_name) = 'java' ORDER BY created_at LIMIT 1;
    SELECT subject_id INTO web_subject_id FROM subjects WHERE lower(subject_name) = 'web' ORDER BY created_at LIMIT 1;
    SELECT subject_id INTO database_subject_id FROM subjects WHERE lower(subject_name) = 'database' ORDER BY created_at LIMIT 1;
    SELECT subject_id INTO spring_subject_id FROM subjects WHERE lower(subject_name) = 'spring boot' ORDER BY created_at LIMIT 1;

    -- Remove the previous version of this demo data before inserting it again.
    DELETE FROM report_classrooms
    WHERE report_id IN (
        '91000000-0000-4000-8000-000000001601',
        '91000000-0000-4000-8000-000000001602',
        '91000000-0000-4000-8000-000000001603'
    );

    DELETE FROM user_activity_logs
    WHERE user_activity_log_id IN (
        '92000000-0000-4000-8000-000000001701',
        '92000000-0000-4000-8000-000000001702',
        '92000000-0000-4000-8000-000000001703',
        '92000000-0000-4000-8000-000000001704',
        '92000000-0000-4000-8000-000000001705',
        '92000000-0000-4000-8000-000000001706'
    );

    DELETE FROM user_notifications
    WHERE user_notification_id IN (
        '8f000000-0000-4000-8000-000000001401',
        '8f000000-0000-4000-8000-000000001402',
        '8f000000-0000-4000-8000-000000001403',
        '8f000000-0000-4000-8000-000000001404',
        '8f000000-0000-4000-8000-000000001405',
        '8f000000-0000-4000-8000-000000001406',
        '8f000000-0000-4000-8000-000000001407'
    );

    DELETE FROM notifications
    WHERE notification_id IN (
        '8e000000-0000-4000-8000-000000001301',
        '8e000000-0000-4000-8000-000000001302',
        '8e000000-0000-4000-8000-000000001303',
        '8e000000-0000-4000-8000-000000001304',
        '8e000000-0000-4000-8000-000000001305'
    );

    DELETE FROM chat_mentions
    WHERE chat_mention_id IN (
        '8d000000-0000-4000-8000-000000001201',
        '8d000000-0000-4000-8000-000000001202'
    );

    DELETE FROM chat_messages
    WHERE chat_message_id IN (
        '8c000000-0000-4000-8000-000000001101',
        '8c000000-0000-4000-8000-000000001102',
        '8c000000-0000-4000-8000-000000001103',
        '8c000000-0000-4000-8000-000000001104',
        '8c000000-0000-4000-8000-000000001105',
        '8c000000-0000-4000-8000-000000001106'
    );

    DELETE FROM meeting_participant_sessions
    WHERE meeting_participant_session_id IN (
        '8b000000-0000-4000-8000-000000001001',
        '8b000000-0000-4000-8000-000000001002',
        '8b000000-0000-4000-8000-000000001003',
        '8b000000-0000-4000-8000-000000001004',
        '8b000000-0000-4000-8000-000000001005',
        '8b000000-0000-4000-8000-000000001006'
    );

    DELETE FROM meeting_rooms
    WHERE meeting_room_id IN (
        '8a000000-0000-4000-8000-000000000901',
        '8a000000-0000-4000-8000-000000000902',
        '8a000000-0000-4000-8000-000000000903'
    )
       OR assessment_id IN (rest_assessment_id, capstone_assessment_id, database_assessment_id);

    DELETE FROM calendar_events
    WHERE calendar_event_id IN (
        '90000000-0000-4000-8000-000000001501',
        '90000000-0000-4000-8000-000000001502',
        '90000000-0000-4000-8000-000000001503',
        '90000000-0000-4000-8000-000000001504',
        '90000000-0000-4000-8000-000000001505'
    );

    DELETE FROM reports
    WHERE report_id IN (
        '91000000-0000-4000-8000-000000001601',
        '91000000-0000-4000-8000-000000001602',
        '91000000-0000-4000-8000-000000001603'
    );

    DELETE FROM grades
    WHERE grade_id IN (
        '87000000-0000-4000-8000-000000000601',
        '87000000-0000-4000-8000-000000000602',
        '87000000-0000-4000-8000-000000000603',
        '87000000-0000-4000-8000-000000000604',
        '87000000-0000-4000-8000-000000000605',
        '87000000-0000-4000-8000-000000000606',
        '87000000-0000-4000-8000-000000000607',
        '87000000-0000-4000-8000-000000000608',
        '87000000-0000-4000-8000-000000000609',
        '87000000-0000-4000-8000-000000000610',
        '87000000-0000-4000-8000-000000000611',
        '87000000-0000-4000-8000-000000000612'
    );

    DELETE FROM submission_resources
    WHERE submission_resource_id IN (
        '88000000-0000-4000-8000-000000000701',
        '88000000-0000-4000-8000-000000000702',
        '88000000-0000-4000-8000-000000000703',
        '88000000-0000-4000-8000-000000000704',
        '88000000-0000-4000-8000-000000000705'
    );

    DELETE FROM submissions
    WHERE submission_id IN (
        '86000000-0000-4000-8000-000000000501',
        '86000000-0000-4000-8000-000000000502',
        '86000000-0000-4000-8000-000000000503',
        '86000000-0000-4000-8000-000000000504',
        '86000000-0000-4000-8000-000000000505',
        '86000000-0000-4000-8000-000000000506',
        '86000000-0000-4000-8000-000000000507',
        '86000000-0000-4000-8000-000000000508',
        '86000000-0000-4000-8000-000000000509',
        '86000000-0000-4000-8000-000000000510',
        '86000000-0000-4000-8000-000000000511',
        '86000000-0000-4000-8000-000000000512',
        '86000000-0000-4000-8000-000000000513',
        '86000000-0000-4000-8000-000000000514',
        '86000000-0000-4000-8000-000000000515',
        '86000000-0000-4000-8000-000000000516',
        '86000000-0000-4000-8000-000000000517',
        '86000000-0000-4000-8000-000000000518'
    );

    DELETE FROM work_sessions
    WHERE work_session_id IN (
        '89000000-0000-4000-8000-000000000801',
        '89000000-0000-4000-8000-000000000802',
        '89000000-0000-4000-8000-000000000803',
        '89000000-0000-4000-8000-000000000804',
        '89000000-0000-4000-8000-000000000805',
        '89000000-0000-4000-8000-000000000806',
        '89000000-0000-4000-8000-000000000807'
    );

    DELETE FROM assessment_resources
    WHERE assessment_resource_id IN (
        '85000000-0000-4000-8000-000000000401',
        '85000000-0000-4000-8000-000000000402',
        '85000000-0000-4000-8000-000000000403',
        '85000000-0000-4000-8000-000000000404',
        '85000000-0000-4000-8000-000000000405',
        '85000000-0000-4000-8000-000000000406'
    );

    DELETE FROM assessment_assigns
    WHERE assessment_assign_id IN (
        '84000000-0000-4000-8000-000000000301',
        '84000000-0000-4000-8000-000000000302',
        '84000000-0000-4000-8000-000000000303',
        '84000000-0000-4000-8000-000000000304',
        '84000000-0000-4000-8000-000000000305',
        '84000000-0000-4000-8000-000000000306',
        '84000000-0000-4000-8000-000000000307',
        '84000000-0000-4000-8000-000000000308',
        '84000000-0000-4000-8000-000000000309'
    );

    DELETE FROM subject_details
    WHERE user_id IN (
        '82000000-0000-4000-8000-000000000101',
        '82000000-0000-4000-8000-000000000102',
        '82000000-0000-4000-8000-000000000103',
        '82000000-0000-4000-8000-000000000104',
        '82000000-0000-4000-8000-000000000105',
        '82000000-0000-4000-8000-000000000106',
        '82000000-0000-4000-8000-000000000107',
        '82000000-0000-4000-8000-000000000108'
    )
       OR (user_id = teacher_id AND subject_id IN (java_subject_id, web_subject_id, database_subject_id, spring_subject_id));

    DELETE FROM users
    WHERE user_id IN (
        '82000000-0000-4000-8000-000000000101',
        '82000000-0000-4000-8000-000000000102',
        '82000000-0000-4000-8000-000000000103',
        '82000000-0000-4000-8000-000000000104',
        '82000000-0000-4000-8000-000000000105',
        '82000000-0000-4000-8000-000000000106',
        '82000000-0000-4000-8000-000000000107',
        '82000000-0000-4000-8000-000000000108'
    );

    WITH student_rows (
        user_id, keycloak_user_id, username, first_name, last_name, email,
        gender, dob, address, profile_image
    ) AS (
        VALUES
        ('82000000-0000-4000-8000-000000000101'::uuid, '83000000-0000-4000-8000-000000000101'::uuid, 'dara.sok', 'Dara', 'Sok', 'dara.sok@student.hrdroom.test', 'MALE', DATE '2003-02-12', 'Phnom Penh, Cambodia', 'https://assets.hrdroom.local/avatars/dara-sok.png'),
        ('82000000-0000-4000-8000-000000000102'::uuid, '83000000-0000-4000-8000-000000000102'::uuid, 'sophea.kim', 'Sophea', 'Kim', 'sophea.kim@student.hrdroom.test', 'FEMALE', DATE '2002-11-04', 'Kandal, Cambodia', 'https://assets.hrdroom.local/avatars/sophea-kim.png'),
        ('82000000-0000-4000-8000-000000000103'::uuid, '83000000-0000-4000-8000-000000000103'::uuid, 'malin.chan', 'Malin', 'Chan', 'malin.chan@student.hrdroom.test', 'FEMALE', DATE '2003-07-19', 'Battambang, Cambodia', 'https://assets.hrdroom.local/avatars/malin-chan.png'),
        ('82000000-0000-4000-8000-000000000104'::uuid, '83000000-0000-4000-8000-000000000104'::uuid, 'ratha.tep', 'Ratha', 'Tep', 'ratha.tep@student.hrdroom.test', 'MALE', DATE '2001-09-27', 'Siem Reap, Cambodia', 'https://assets.hrdroom.local/avatars/ratha-tep.png'),
        ('82000000-0000-4000-8000-000000000105'::uuid, '83000000-0000-4000-8000-000000000105'::uuid, 'sreynich.orn', 'Sreynich', 'Orn', 'sreynich.orn@student.hrdroom.test', 'FEMALE', DATE '2004-01-08', 'Takeo, Cambodia', 'https://assets.hrdroom.local/avatars/sreynich-orn.png'),
        ('82000000-0000-4000-8000-000000000106'::uuid, '83000000-0000-4000-8000-000000000106'::uuid, 'vicheka.heng', 'Vicheka', 'Heng', 'vicheka.heng@student.hrdroom.test', 'MALE', DATE '2002-05-30', 'Kampong Cham, Cambodia', 'https://assets.hrdroom.local/avatars/vicheka-heng.png'),
        ('82000000-0000-4000-8000-000000000107'::uuid, '83000000-0000-4000-8000-000000000107'::uuid, 'pisey.long', 'Pisey', 'Long', 'pisey.long@student.hrdroom.test', 'FEMALE', DATE '2003-10-14', 'Prey Veng, Cambodia', 'https://assets.hrdroom.local/avatars/pisey-long.png'),
        ('82000000-0000-4000-8000-000000000108'::uuid, '83000000-0000-4000-8000-000000000108'::uuid, 'mony.chea', 'Mony', 'Chea', 'mony.chea@student.hrdroom.test', 'MALE', DATE '2002-03-22', 'Kampot, Cambodia', 'https://assets.hrdroom.local/avatars/mony-chea.png')
    )
    INSERT INTO users (
        user_id, keycloak_user_id, username, first_name, last_name, email,
        gender, dob, address, profile_image, is_verified, last_login_at,
        is_deleted, time_zone, role_id, academic_year_id
    )
    SELECT
        r.user_id, r.keycloak_user_id, r.username, r.first_name, r.last_name, r.email,
        r.gender::gender_enum, r.dob, r.address, r.profile_image, true,
        timestamptz '2026-05-19 17:30:00+07', false, 'Asia/Phnom_Penh',
        student_role_id, NULL
    FROM student_rows r
    WHERE NOT EXISTS (SELECT 1 FROM users u WHERE lower(u.email) = lower(r.email));

    WITH subject_rows (subject_name, description) AS (
        VALUES
        ('Java', 'Java programming language and object-oriented design'),
        ('Web', 'Modern web development fundamentals'),
        ('Database', 'Relational database design, SQL, and performance'),
        ('Spring Boot', 'Spring Boot services, APIs, security, and testing')
    )
    INSERT INTO subjects (subject_name, description, is_deleted)
    SELECT r.subject_name, r.description, false
    FROM subject_rows r
    WHERE NOT EXISTS (SELECT 1 FROM subjects s WHERE lower(s.subject_name) = lower(r.subject_name));

    WITH subject_rows (subject_name, description) AS (
        VALUES
        ('Java', 'Java programming language and object-oriented design'),
        ('Web', 'Modern web development fundamentals'),
        ('Database', 'Relational database design, SQL, and performance'),
        ('Spring Boot', 'Spring Boot services, APIs, security, and testing')
    )
    UPDATE subjects s
    SET description = r.description,
        is_deleted = false,
        updated_at = current_timestamp
    FROM subject_rows r
    WHERE lower(s.subject_name) = lower(r.subject_name);

    SELECT subject_id INTO java_subject_id FROM subjects WHERE lower(subject_name) = 'java' ORDER BY created_at LIMIT 1;
    SELECT subject_id INTO web_subject_id FROM subjects WHERE lower(subject_name) = 'web' ORDER BY created_at LIMIT 1;
    SELECT subject_id INTO database_subject_id FROM subjects WHERE lower(subject_name) = 'database' ORDER BY created_at LIMIT 1;
    SELECT subject_id INTO spring_subject_id FROM subjects WHERE lower(subject_name) = 'spring boot' ORDER BY created_at LIMIT 1;

    INSERT INTO subject_details (subject_detail_id, subject_id, user_id)
    SELECT gen_random_uuid(), subject_id, teacher_id
    FROM (VALUES (java_subject_id), (web_subject_id), (database_subject_id), (spring_subject_id)) AS subject_list(subject_id)
    WHERE subject_id IS NOT NULL
      AND NOT EXISTS (
          SELECT 1 FROM subject_details sd
          WHERE sd.subject_id = subject_list.subject_id AND sd.user_id = teacher_id
      );

    WITH student_rows (email) AS (
        VALUES
        ('dara.sok@student.hrdroom.test'),
        ('sophea.kim@student.hrdroom.test'),
        ('malin.chan@student.hrdroom.test'),
        ('ratha.tep@student.hrdroom.test'),
        ('sreynich.orn@student.hrdroom.test'),
        ('vicheka.heng@student.hrdroom.test'),
        ('pisey.long@student.hrdroom.test'),
        ('mony.chea@student.hrdroom.test')
    )
    INSERT INTO subject_details (subject_detail_id, subject_id, user_id)
    SELECT gen_random_uuid(), subject_list.subject_id, u.user_id
    FROM student_rows r
    JOIN users u ON lower(u.email) = lower(r.email)
    CROSS JOIN (VALUES (java_subject_id), (database_subject_id), (spring_subject_id)) AS subject_list(subject_id)
    WHERE subject_list.subject_id IS NOT NULL
      AND NOT EXISTS (
          SELECT 1 FROM subject_details sd
          WHERE sd.subject_id = subject_list.subject_id AND sd.user_id = u.user_id
      );

    WITH assessment_rows (
        assessment_id, title, grading_rubric, description, max_score,
        assessment_type, status, start_at, due_at, required_daily_minutes,
        allow_late_submissions, subject_id
    ) AS (
        VALUES
        (rest_assessment_id, 'REST API Design Sprint', 'API design, validation, persistence, error handling, and documentation', 'Build a production-style REST API for course resource management.', 100, 'ASSIGNMENT', 'CLOSED', timestamptz '2026-05-02 09:00:00+07', timestamptz '2026-05-10 23:59:00+07', 90, true, java_subject_id),
        (capstone_assessment_id, 'Spring Boot Capstone Checkpoint', 'Architecture, security, testing, database usage, and presentation readiness', 'Midpoint checkpoint for the HRD Room capstone service.', 100, 'MINI_PROJECT', 'IN_PROGRESS', timestamptz '2026-05-13 09:00:00+07', timestamptz '2026-05-27 23:59:00+07', 120, true, spring_subject_id),
        (database_assessment_id, 'Database Indexing Lab', 'Query plan explanation, index choice, correctness, and benchmark notes', 'Optimize slow reporting queries and explain the execution plan.', 100, 'PRACTICE', 'CLOSED', timestamptz '2026-04-28 09:00:00+07', timestamptz '2026-05-06 23:59:00+07', 60, false, database_subject_id),
        (web_assessment_id, 'Web Accessibility Audit', 'Semantic HTML, keyboard navigation, contrast, forms, and final report quality', 'Audit a dashboard screen and submit accessibility fixes.', 100, 'HOMEWORK', 'NOT_YET', timestamptz '2026-05-29 09:00:00+07', timestamptz '2026-06-05 23:59:00+07', 45, true, web_subject_id),
        (archived_assessment_id, 'Legacy JSP Migration Review', 'Code review notes, migration risk, and issue prioritization', 'Archived migration review used for historical reporting samples.', 100, 'HOMEWORK', 'ARCHIVED', timestamptz '2026-04-08 09:00:00+07', timestamptz '2026-04-18 23:59:00+07', 45, false, java_subject_id)
    )
    INSERT INTO assessments (
        assessment_id, title, grading_rubric, description, max_score,
        assessment_type, status, start_at, due_at, required_daily_minutes,
        allow_late_submissions, created_time_zone, is_deleted, user_id, subject_id
    )
    SELECT
        r.assessment_id, r.title, r.grading_rubric, r.description, r.max_score,
        r.assessment_type::assessment_type_enum, r.status::assessment_status_enum,
        r.start_at, r.due_at, r.required_daily_minutes,
        r.allow_late_submissions, 'Asia/Phnom_Penh', false, teacher_id, r.subject_id
    FROM assessment_rows r
    ON CONFLICT (assessment_id) DO UPDATE
    SET title = EXCLUDED.title,
        grading_rubric = EXCLUDED.grading_rubric,
        description = EXCLUDED.description,
        max_score = EXCLUDED.max_score,
        assessment_type = EXCLUDED.assessment_type,
        status = EXCLUDED.status,
        start_at = EXCLUDED.start_at,
        due_at = EXCLUDED.due_at,
        required_daily_minutes = EXCLUDED.required_daily_minutes,
        allow_late_submissions = EXCLUDED.allow_late_submissions,
        created_time_zone = EXCLUDED.created_time_zone,
        is_deleted = false,
        user_id = EXCLUDED.user_id,
        subject_id = EXCLUDED.subject_id,
        updated_at = current_timestamp;

    WITH rows (assessment_assign_id, assessment_id, classroom_id, assigned_at) AS (
        VALUES
        ('84000000-0000-4000-8000-000000000301'::uuid, rest_assessment_id, pp_class_id, timestamptz '2026-05-02 09:15:00+07'),
        ('84000000-0000-4000-8000-000000000302'::uuid, rest_assessment_id, sr_class_id, timestamptz '2026-05-02 09:15:00+07'),
        ('84000000-0000-4000-8000-000000000303'::uuid, capstone_assessment_id, pp_class_id, timestamptz '2026-05-13 09:20:00+07'),
        ('84000000-0000-4000-8000-000000000304'::uuid, capstone_assessment_id, sr_class_id, timestamptz '2026-05-13 09:20:00+07'),
        ('84000000-0000-4000-8000-000000000305'::uuid, capstone_assessment_id, remote_class_id, timestamptz '2026-05-13 09:20:00+07'),
        ('84000000-0000-4000-8000-000000000306'::uuid, database_assessment_id, pp_class_id, timestamptz '2026-04-28 09:15:00+07'),
        ('84000000-0000-4000-8000-000000000307'::uuid, database_assessment_id, sr_class_id, timestamptz '2026-04-28 09:15:00+07'),
        ('84000000-0000-4000-8000-000000000308'::uuid, web_assessment_id, remote_class_id, timestamptz '2026-05-29 09:15:00+07'),
        ('84000000-0000-4000-8000-000000000309'::uuid, archived_assessment_id, pp_class_id, timestamptz '2026-04-08 09:15:00+07')
    )
    INSERT INTO assessment_assigns (assessment_assign_id, classroom_id, assessment_id, assigned_at)
    SELECT assessment_assign_id, classroom_id, assessment_id, assigned_at
    FROM rows
    ON CONFLICT (assessment_assign_id) DO UPDATE
    SET classroom_id = EXCLUDED.classroom_id,
        assessment_id = EXCLUDED.assessment_id,
        assigned_at = EXCLUDED.assigned_at;

    WITH rows (
        assessment_resource_id, assessment_id, file_name, resources_url,
        mime_type, file_size_bytes, resource_type
    ) AS (
        VALUES
        ('85000000-0000-4000-8000-000000000401'::uuid, rest_assessment_id, 'rest-api-design-brief.pdf', 'https://assets.hrdroom.local/assessments/rest-api-design-brief.pdf', 'application/pdf', 482310, 'FILE'),
        ('85000000-0000-4000-8000-000000000402'::uuid, rest_assessment_id, 'OpenAPI Starter Template', 'https://github.com/hrd-room/demo-rest-api-template', 'text/uri-list', NULL, 'LINK'),
        ('85000000-0000-4000-8000-000000000403'::uuid, capstone_assessment_id, 'capstone-checkpoint-rubric.pdf', 'https://assets.hrdroom.local/assessments/capstone-checkpoint-rubric.pdf', 'application/pdf', 391220, 'FILE'),
        ('85000000-0000-4000-8000-000000000404'::uuid, capstone_assessment_id, 'deployment-readiness-checklist.xlsx', 'https://assets.hrdroom.local/assessments/deployment-readiness-checklist.xlsx', 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet', 72184, 'FILE'),
        ('85000000-0000-4000-8000-000000000405'::uuid, database_assessment_id, 'indexing-lab-dataset.sql', 'https://assets.hrdroom.local/assessments/indexing-lab-dataset.sql', 'application/sql', 188420, 'FILE'),
        ('85000000-0000-4000-8000-000000000406'::uuid, web_assessment_id, 'WCAG Quick Reference', 'https://www.w3.org/WAI/WCAG22/quickref/', 'text/uri-list', NULL, 'LINK')
    )
    INSERT INTO assessment_resources (
        assessment_resource_id, file_name, resources_url, mime_type,
        file_size_bytes, resource_type, assessment_id
    )
    SELECT assessment_resource_id, file_name, resources_url, mime_type,
           file_size_bytes, resource_type::resource_type_enum, assessment_id
    FROM rows
    ON CONFLICT (assessment_resource_id) DO UPDATE
    SET file_name = EXCLUDED.file_name,
        resources_url = EXCLUDED.resources_url,
        mime_type = EXCLUDED.mime_type,
        file_size_bytes = EXCLUDED.file_size_bytes,
        resource_type = EXCLUDED.resource_type,
        assessment_id = EXCLUDED.assessment_id,
        updated_at = current_timestamp;

    WITH rows (
        submission_id, assessment_id, student_email, status,
        is_resubmission, submitted_at, student_notes
    ) AS (
        VALUES
        ('86000000-0000-4000-8000-000000000501'::uuid, rest_assessment_id, 'dara.sok@student.hrdroom.test', 'GRADED', false, timestamptz '2026-05-09 21:34:00+07', 'Completed controller, service, repository, and validation layers.'),
        ('86000000-0000-4000-8000-000000000502'::uuid, rest_assessment_id, 'sophea.kim@student.hrdroom.test', 'GRADED', false, timestamptz '2026-05-10 18:12:00+07', 'Included OpenAPI documentation and integration tests.'),
        ('86000000-0000-4000-8000-000000000503'::uuid, rest_assessment_id, 'malin.chan@student.hrdroom.test', 'GRADED', false, timestamptz '2026-05-10 22:45:00+07', 'Validation is complete; caching was left out of scope.'),
        ('86000000-0000-4000-8000-000000000504'::uuid, rest_assessment_id, 'ratha.tep@student.hrdroom.test', 'LATE', false, timestamptz '2026-05-11 10:20:00+07', 'Late because deployment failed on first attempt.'),
        ('86000000-0000-4000-8000-000000000505'::uuid, rest_assessment_id, 'sreynich.orn@student.hrdroom.test', 'RESUBMITTED', true, timestamptz '2026-05-12 16:05:00+07', 'Resubmitted after fixing response DTO mapping.'),
        ('86000000-0000-4000-8000-000000000506'::uuid, rest_assessment_id, 'vicheka.heng@student.hrdroom.test', 'GRADED', false, timestamptz '2026-05-10 19:40:00+07', 'Added pagination and filtering examples.'),
        ('86000000-0000-4000-8000-000000000507'::uuid, rest_assessment_id, 'pisey.long@student.hrdroom.test', 'SUBMITTED', false, timestamptz '2026-05-10 23:20:00+07', 'Submitted implementation and README.'),
        ('86000000-0000-4000-8000-000000000508'::uuid, capstone_assessment_id, 'dara.sok@student.hrdroom.test', 'SUBMITTED', false, timestamptz '2026-05-18 20:15:00+07', 'Checkpoint branch and short demo video are ready.'),
        ('86000000-0000-4000-8000-000000000509'::uuid, capstone_assessment_id, 'sophea.kim@student.hrdroom.test', 'SUBMITTED', false, timestamptz '2026-05-18 21:42:00+07', 'Auth and reporting modules are integrated.'),
        ('86000000-0000-4000-8000-000000000510'::uuid, capstone_assessment_id, 'malin.chan@student.hrdroom.test', 'LATE', false, timestamptz '2026-05-20 00:25:00+07', 'Need review on SQL query performance.'),
        ('86000000-0000-4000-8000-000000000511'::uuid, capstone_assessment_id, 'ratha.tep@student.hrdroom.test', 'RESUBMITTED', true, timestamptz '2026-05-19 15:12:00+07', 'Second submission fixes Docker compose environment variables.'),
        ('86000000-0000-4000-8000-000000000512'::uuid, capstone_assessment_id, 'sreynich.orn@student.hrdroom.test', 'PENDING', false, timestamptz '2026-05-19 09:30:00+07', 'Draft checkpoint saved for mentor feedback.'),
        ('86000000-0000-4000-8000-000000000513'::uuid, database_assessment_id, 'dara.sok@student.hrdroom.test', 'GRADED', false, timestamptz '2026-05-05 15:30:00+07', 'Explained b-tree index selection and included EXPLAIN ANALYZE output.'),
        ('86000000-0000-4000-8000-000000000514'::uuid, database_assessment_id, 'sophea.kim@student.hrdroom.test', 'GRADED', false, timestamptz '2026-05-05 17:18:00+07', 'Benchmarks included before and after indexes.'),
        ('86000000-0000-4000-8000-000000000515'::uuid, database_assessment_id, 'malin.chan@student.hrdroom.test', 'GRADED', false, timestamptz '2026-05-06 20:04:00+07', 'Good analysis of composite indexes.'),
        ('86000000-0000-4000-8000-000000000516'::uuid, database_assessment_id, 'ratha.tep@student.hrdroom.test', 'LATE', false, timestamptz '2026-05-07 08:45:00+07', 'Late submission with partial benchmark evidence.'),
        ('86000000-0000-4000-8000-000000000517'::uuid, archived_assessment_id, 'dara.sok@student.hrdroom.test', 'GRADED', false, timestamptz '2026-04-17 18:10:00+07', 'Reviewed migration blockers and test risks.'),
        ('86000000-0000-4000-8000-000000000518'::uuid, archived_assessment_id, 'sophea.kim@student.hrdroom.test', 'GRADED', false, timestamptz '2026-04-18 12:22:00+07', 'Prioritized JSP pages by business impact.')
    )
    INSERT INTO submissions (
        submission_id, status, is_resubmission, submitted_at,
        student_notes, is_deleted, user_id, assessment_id
    )
    SELECT
        r.submission_id, r.status::submission_status_enum, r.is_resubmission,
        r.submitted_at, r.student_notes, false, u.user_id, r.assessment_id
    FROM rows r
    JOIN users u ON lower(u.email) = lower(r.student_email)
    ON CONFLICT (submission_id) DO UPDATE
    SET status = EXCLUDED.status,
        is_resubmission = EXCLUDED.is_resubmission,
        submitted_at = EXCLUDED.submitted_at,
        student_notes = EXCLUDED.student_notes,
        is_deleted = false,
        user_id = EXCLUDED.user_id,
        assessment_id = EXCLUDED.assessment_id,
        updated_at = current_timestamp;

    WITH rows (grade_id, submission_id, student_email, score, feedback, graded_at) AS (
        VALUES
        ('87000000-0000-4000-8000-000000000601'::uuid, '86000000-0000-4000-8000-000000000501'::uuid, 'dara.sok@student.hrdroom.test', 94.00, 'Strong API boundaries and complete validation coverage.', timestamptz '2026-05-12 09:30:00+07'),
        ('87000000-0000-4000-8000-000000000602'::uuid, '86000000-0000-4000-8000-000000000502'::uuid, 'sophea.kim@student.hrdroom.test', 88.00, 'Good implementation with clear documentation.', timestamptz '2026-05-12 09:45:00+07'),
        ('87000000-0000-4000-8000-000000000603'::uuid, '86000000-0000-4000-8000-000000000503'::uuid, 'malin.chan@student.hrdroom.test', 81.00, 'Solid work; error response consistency needs polish.', timestamptz '2026-05-12 10:00:00+07'),
        ('87000000-0000-4000-8000-000000000604'::uuid, '86000000-0000-4000-8000-000000000504'::uuid, 'ratha.tep@student.hrdroom.test', 66.00, 'Core endpoints work, but late submission and missing tests reduced score.', timestamptz '2026-05-12 10:15:00+07'),
        ('87000000-0000-4000-8000-000000000605'::uuid, '86000000-0000-4000-8000-000000000505'::uuid, 'sreynich.orn@student.hrdroom.test', 73.00, 'Resubmission fixed mapping issues; pagination still incomplete.', timestamptz '2026-05-12 10:30:00+07'),
        ('87000000-0000-4000-8000-000000000606'::uuid, '86000000-0000-4000-8000-000000000506'::uuid, 'vicheka.heng@student.hrdroom.test', 91.00, 'Clean filtering implementation and good README.', timestamptz '2026-05-12 10:45:00+07'),
        ('87000000-0000-4000-8000-000000000607'::uuid, '86000000-0000-4000-8000-000000000513'::uuid, 'dara.sok@student.hrdroom.test', 96.00, 'Excellent query analysis and benchmark evidence.', timestamptz '2026-05-08 09:30:00+07'),
        ('87000000-0000-4000-8000-000000000608'::uuid, '86000000-0000-4000-8000-000000000514'::uuid, 'sophea.kim@student.hrdroom.test', 84.00, 'Good index choices with readable notes.', timestamptz '2026-05-08 09:45:00+07'),
        ('87000000-0000-4000-8000-000000000609'::uuid, '86000000-0000-4000-8000-000000000515'::uuid, 'malin.chan@student.hrdroom.test', 79.00, 'Composite index analysis is correct; benchmark table needs more detail.', timestamptz '2026-05-08 10:00:00+07'),
        ('87000000-0000-4000-8000-000000000610'::uuid, '86000000-0000-4000-8000-000000000516'::uuid, 'ratha.tep@student.hrdroom.test', 58.00, 'Late and incomplete benchmark evidence.', timestamptz '2026-05-08 10:15:00+07'),
        ('87000000-0000-4000-8000-000000000611'::uuid, '86000000-0000-4000-8000-000000000517'::uuid, 'dara.sok@student.hrdroom.test', 89.00, 'Clear migration risk summary.', timestamptz '2026-04-19 09:20:00+07'),
        ('87000000-0000-4000-8000-000000000612'::uuid, '86000000-0000-4000-8000-000000000518'::uuid, 'sophea.kim@student.hrdroom.test', 92.00, 'Strong prioritization and practical rollout notes.', timestamptz '2026-04-19 09:35:00+07')
    )
    INSERT INTO grades (grade_id, score, feedback, graded_at, submission_id, user_id)
    SELECT r.grade_id, r.score, r.feedback, r.graded_at, r.submission_id, u.user_id
    FROM rows r
    JOIN users u ON lower(u.email) = lower(r.student_email)
    ON CONFLICT (grade_id) DO UPDATE
    SET score = EXCLUDED.score,
        feedback = EXCLUDED.feedback,
        graded_at = EXCLUDED.graded_at,
        submission_id = EXCLUDED.submission_id,
        user_id = EXCLUDED.user_id;

    WITH rows (submission_resource_id, submission_id, file_name, resource_url, mime_type, uploaded_at) AS (
        VALUES
        ('88000000-0000-4000-8000-000000000701'::uuid, '86000000-0000-4000-8000-000000000501'::uuid, 'dara-rest-api.zip', 'https://assets.hrdroom.local/submissions/dara-rest-api.zip', 'application/zip', timestamptz '2026-05-09 21:34:00+07'),
        ('88000000-0000-4000-8000-000000000702'::uuid, '86000000-0000-4000-8000-000000000502'::uuid, 'sophea-openapi.yaml', 'https://assets.hrdroom.local/submissions/sophea-openapi.yaml', 'application/yaml', timestamptz '2026-05-10 18:12:00+07'),
        ('88000000-0000-4000-8000-000000000703'::uuid, '86000000-0000-4000-8000-000000000508'::uuid, 'dara-capstone-checkpoint.mp4', 'https://assets.hrdroom.local/submissions/dara-capstone-checkpoint.mp4', 'video/mp4', timestamptz '2026-05-18 20:15:00+07'),
        ('88000000-0000-4000-8000-000000000704'::uuid, '86000000-0000-4000-8000-000000000513'::uuid, 'dara-indexing-lab-report.pdf', 'https://assets.hrdroom.local/submissions/dara-indexing-lab-report.pdf', 'application/pdf', timestamptz '2026-05-05 15:30:00+07'),
        ('88000000-0000-4000-8000-000000000705'::uuid, '86000000-0000-4000-8000-000000000514'::uuid, 'sophea-index-benchmark.xlsx', 'https://assets.hrdroom.local/submissions/sophea-index-benchmark.xlsx', 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet', timestamptz '2026-05-05 17:18:00+07')
    )
    INSERT INTO submission_resources (
        submission_resource_id, file_name, resource_url, mime_type, uploaded_at, submission_id
    )
    SELECT submission_resource_id, file_name, resource_url, mime_type, uploaded_at, submission_id
    FROM rows
    ON CONFLICT (submission_resource_id) DO UPDATE
    SET file_name = EXCLUDED.file_name,
        resource_url = EXCLUDED.resource_url,
        mime_type = EXCLUDED.mime_type,
        uploaded_at = EXCLUDED.uploaded_at,
        submission_id = EXCLUDED.submission_id,
        updated_at = current_timestamp;

    WITH rows (work_session_id, assessment_id, student_email, started_at, ended_at) AS (
        VALUES
        ('89000000-0000-4000-8000-000000000801'::uuid, rest_assessment_id, 'dara.sok@student.hrdroom.test', timestamptz '2026-05-04 19:00:00+07', timestamptz '2026-05-04 21:15:00+07'),
        ('89000000-0000-4000-8000-000000000802'::uuid, rest_assessment_id, 'sophea.kim@student.hrdroom.test', timestamptz '2026-05-05 20:00:00+07', timestamptz '2026-05-05 22:05:00+07'),
        ('89000000-0000-4000-8000-000000000803'::uuid, rest_assessment_id, 'malin.chan@student.hrdroom.test', timestamptz '2026-05-07 18:30:00+07', timestamptz '2026-05-07 20:10:00+07'),
        ('89000000-0000-4000-8000-000000000804'::uuid, capstone_assessment_id, 'dara.sok@student.hrdroom.test', timestamptz '2026-05-17 19:00:00+07', timestamptz '2026-05-17 22:20:00+07'),
        ('89000000-0000-4000-8000-000000000805'::uuid, capstone_assessment_id, 'sophea.kim@student.hrdroom.test', timestamptz '2026-05-18 18:15:00+07', timestamptz '2026-05-18 21:40:00+07'),
        ('89000000-0000-4000-8000-000000000806'::uuid, capstone_assessment_id, 'malin.chan@student.hrdroom.test', timestamptz '2026-05-19 20:00:00+07', timestamptz '2026-05-20 00:20:00+07'),
        ('89000000-0000-4000-8000-000000000807'::uuid, database_assessment_id, 'ratha.tep@student.hrdroom.test', timestamptz '2026-05-06 21:00:00+07', timestamptz '2026-05-07 00:30:00+07')
    )
    INSERT INTO work_sessions (work_session_id, started_at, ended_at, user_id, assessment_id)
    SELECT r.work_session_id, r.started_at, r.ended_at, u.user_id, r.assessment_id
    FROM rows r
    JOIN users u ON lower(u.email) = lower(r.student_email)
    ON CONFLICT (work_session_id) DO UPDATE
    SET started_at = EXCLUDED.started_at,
        ended_at = EXCLUDED.ended_at,
        user_id = EXCLUDED.user_id,
        assessment_id = EXCLUDED.assessment_id;

    WITH rows (meeting_room_id, assessment_id, title, status, closed_at) AS (
        VALUES
        ('8a000000-0000-4000-8000-000000000901'::uuid, rest_assessment_id, 'REST API Review Room', 'CLOSED', timestamptz '2026-05-12 11:30:00+07'),
        ('8a000000-0000-4000-8000-000000000902'::uuid, capstone_assessment_id, 'Capstone Checkpoint Help Room', 'OPENED', NULL),
        ('8a000000-0000-4000-8000-000000000903'::uuid, database_assessment_id, 'Database Indexing Lab Review', 'CLOSED', timestamptz '2026-05-08 11:00:00+07')
    )
    INSERT INTO meeting_rooms (meeting_room_id, title, status, closed_at, assessment_id)
    SELECT meeting_room_id, title, status::meeting_status_enum, closed_at, assessment_id
    FROM rows
    ON CONFLICT (meeting_room_id) DO UPDATE
    SET title = EXCLUDED.title,
        status = EXCLUDED.status,
        closed_at = EXCLUDED.closed_at,
        assessment_id = EXCLUDED.assessment_id;

    WITH rows (meeting_participant_session_id, assessment_id, user_email, joined_at, left_at) AS (
        VALUES
        ('8b000000-0000-4000-8000-000000001001'::uuid, capstone_assessment_id, 'ahboy5518@gmail.com', timestamptz '2026-05-20 09:00:00+07', NULL),
        ('8b000000-0000-4000-8000-000000001002'::uuid, capstone_assessment_id, 'dara.sok@student.hrdroom.test', timestamptz '2026-05-20 09:03:00+07', NULL),
        ('8b000000-0000-4000-8000-000000001003'::uuid, capstone_assessment_id, 'sophea.kim@student.hrdroom.test', timestamptz '2026-05-20 09:04:00+07', NULL),
        ('8b000000-0000-4000-8000-000000001004'::uuid, capstone_assessment_id, 'malin.chan@student.hrdroom.test', timestamptz '2026-05-20 09:06:00+07', NULL),
        ('8b000000-0000-4000-8000-000000001005'::uuid, rest_assessment_id, 'ahboy5518@gmail.com', timestamptz '2026-05-12 10:00:00+07', timestamptz '2026-05-12 11:30:00+07'),
        ('8b000000-0000-4000-8000-000000001006'::uuid, rest_assessment_id, 'ratha.tep@student.hrdroom.test', timestamptz '2026-05-12 10:05:00+07', timestamptz '2026-05-12 11:15:00+07')
    )
    INSERT INTO meeting_participant_sessions (
        meeting_participant_session_id, joined_at, left_at, meeting_room_id, user_id
    )
    SELECT r.meeting_participant_session_id, r.joined_at, r.left_at, mr.meeting_room_id, u.user_id
    FROM rows r
    JOIN meeting_rooms mr ON mr.assessment_id = r.assessment_id
    JOIN users u ON lower(u.email) = lower(r.user_email)
    ON CONFLICT (meeting_participant_session_id) DO UPDATE
    SET joined_at = EXCLUDED.joined_at,
        left_at = EXCLUDED.left_at,
        meeting_room_id = EXCLUDED.meeting_room_id,
        user_id = EXCLUDED.user_id;

    WITH rows (chat_message_id, assessment_id, user_email, content, created_at) AS (
        VALUES
        ('8c000000-0000-4000-8000-000000001101'::uuid, capstone_assessment_id, 'ahboy5518@gmail.com', 'Please post your blocker before 10:00 so we can review the capstone risks first.', timestamptz '2026-05-20 09:05:00+07'),
        ('8c000000-0000-4000-8000-000000001102'::uuid, capstone_assessment_id, 'malin.chan@student.hrdroom.test', 'The report query is slow after joining grades and submissions.', timestamptz '2026-05-20 09:08:00+07'),
        ('8c000000-0000-4000-8000-000000001103'::uuid, capstone_assessment_id, 'ahboy5518@gmail.com', '@malin.chan add EXPLAIN ANALYZE output and we will compare the indexes.', timestamptz '2026-05-20 09:10:00+07'),
        ('8c000000-0000-4000-8000-000000001104'::uuid, capstone_assessment_id, 'dara.sok@student.hrdroom.test', 'I uploaded the checkpoint video and deployment checklist.', timestamptz '2026-05-20 09:12:00+07'),
        ('8c000000-0000-4000-8000-000000001105'::uuid, rest_assessment_id, 'ratha.tep@student.hrdroom.test', 'I fixed Docker startup but submitted late. Please review the final branch.', timestamptz '2026-05-12 10:12:00+07'),
        ('8c000000-0000-4000-8000-000000001106'::uuid, rest_assessment_id, 'ahboy5518@gmail.com', '@ratha.tep I will grade it with the late policy and leave notes on missing tests.', timestamptz '2026-05-12 10:20:00+07')
    )
    INSERT INTO chat_messages (chat_message_id, content, created_at, meeting_room_id, user_id)
    SELECT r.chat_message_id, r.content, r.created_at, mr.meeting_room_id, u.user_id
    FROM rows r
    JOIN meeting_rooms mr ON mr.assessment_id = r.assessment_id
    JOIN users u ON lower(u.email) = lower(r.user_email)
    ON CONFLICT (chat_message_id) DO UPDATE
    SET content = EXCLUDED.content,
        created_at = EXCLUDED.created_at,
        meeting_room_id = EXCLUDED.meeting_room_id,
        user_id = EXCLUDED.user_id;

    WITH rows (chat_mention_id, chat_message_id, mentioned_email, mention_at) AS (
        VALUES
        ('8d000000-0000-4000-8000-000000001201'::uuid, '8c000000-0000-4000-8000-000000001103'::uuid, 'malin.chan@student.hrdroom.test', timestamptz '2026-05-20 09:10:00+07'),
        ('8d000000-0000-4000-8000-000000001202'::uuid, '8c000000-0000-4000-8000-000000001106'::uuid, 'ratha.tep@student.hrdroom.test', timestamptz '2026-05-12 10:20:00+07')
    )
    INSERT INTO chat_mentions (chat_mention_id, mention_at, chat_message_id, user_id)
    SELECT r.chat_mention_id, r.mention_at, r.chat_message_id, u.user_id
    FROM rows r
    JOIN users u ON lower(u.email) = lower(r.mentioned_email)
    ON CONFLICT (chat_mention_id) DO UPDATE
    SET mention_at = EXCLUDED.mention_at,
        chat_message_id = EXCLUDED.chat_message_id,
        user_id = EXCLUDED.user_id;

    WITH rows (notification_id, title, content, type, created_at) AS (
        VALUES
        ('8e000000-0000-4000-8000-000000001301'::uuid, 'Capstone checkpoint is active', 'Spring Boot Capstone Checkpoint is open until May 27, 2026.', 'ASSESSMENT', timestamptz '2026-05-13 09:20:00+07'),
        ('8e000000-0000-4000-8000-000000001302'::uuid, 'REST API grades published', 'Grades and feedback for REST API Design Sprint are ready.', 'GRADE', timestamptz '2026-05-12 11:00:00+07'),
        ('8e000000-0000-4000-8000-000000001303'::uuid, 'You were mentioned', 'You were mentioned in Capstone Checkpoint Help Room.', 'MENTION', timestamptz '2026-05-20 09:10:00+07'),
        ('8e000000-0000-4000-8000-000000001304'::uuid, 'Meeting room opened', 'Capstone Checkpoint Help Room is open for blocker review.', 'MEETING', timestamptz '2026-05-20 09:00:00+07'),
        ('8e000000-0000-4000-8000-000000001305'::uuid, 'Database lab feedback', 'Database Indexing Lab feedback has been posted.', 'GRADE', timestamptz '2026-05-08 11:15:00+07')
    )
    INSERT INTO notifications (notification_id, title, content, type, created_at)
    SELECT notification_id, title, content, type, created_at
    FROM rows
    ON CONFLICT (notification_id) DO UPDATE
    SET title = EXCLUDED.title,
        content = EXCLUDED.content,
        type = EXCLUDED.type,
        created_at = EXCLUDED.created_at;

    WITH rows (user_notification_id, user_email, notification_id, is_read, read_at, created_at) AS (
        VALUES
        ('8f000000-0000-4000-8000-000000001401'::uuid, 'ahboy5518@gmail.com', '8e000000-0000-4000-8000-000000001301'::uuid, true, timestamptz '2026-05-13 09:35:00+07', timestamptz '2026-05-13 09:20:00+07'),
        ('8f000000-0000-4000-8000-000000001402'::uuid, 'dara.sok@student.hrdroom.test', '8e000000-0000-4000-8000-000000001301'::uuid, true, timestamptz '2026-05-13 10:02:00+07', timestamptz '2026-05-13 09:20:00+07'),
        ('8f000000-0000-4000-8000-000000001403'::uuid, 'sophea.kim@student.hrdroom.test', '8e000000-0000-4000-8000-000000001301'::uuid, false, NULL, timestamptz '2026-05-13 09:20:00+07'),
        ('8f000000-0000-4000-8000-000000001404'::uuid, 'ratha.tep@student.hrdroom.test', '8e000000-0000-4000-8000-000000001302'::uuid, false, NULL, timestamptz '2026-05-12 11:00:00+07'),
        ('8f000000-0000-4000-8000-000000001405'::uuid, 'malin.chan@student.hrdroom.test', '8e000000-0000-4000-8000-000000001303'::uuid, false, NULL, timestamptz '2026-05-20 09:10:00+07'),
        ('8f000000-0000-4000-8000-000000001406'::uuid, 'dara.sok@student.hrdroom.test', '8e000000-0000-4000-8000-000000001304'::uuid, true, timestamptz '2026-05-20 09:04:00+07', timestamptz '2026-05-20 09:00:00+07'),
        ('8f000000-0000-4000-8000-000000001407'::uuid, 'sophea.kim@student.hrdroom.test', '8e000000-0000-4000-8000-000000001305'::uuid, true, timestamptz '2026-05-08 12:00:00+07', timestamptz '2026-05-08 11:15:00+07')
    )
    INSERT INTO user_notifications (
        user_notification_id, is_read, read_at, created_at, user_id, notification_id
    )
    SELECT r.user_notification_id, r.is_read, r.read_at, r.created_at, u.user_id, r.notification_id
    FROM rows r
    JOIN users u ON lower(u.email) = lower(r.user_email)
    ON CONFLICT (user_notification_id) DO UPDATE
    SET is_read = EXCLUDED.is_read,
        read_at = EXCLUDED.read_at,
        created_at = EXCLUDED.created_at,
        user_id = EXCLUDED.user_id,
        notification_id = EXCLUDED.notification_id;

    WITH rows (calendar_event_id, user_email, assessment_id, title, description, start_at, end_at) AS (
        VALUES
        ('90000000-0000-4000-8000-000000001501'::uuid, 'ahboy5518@gmail.com', capstone_assessment_id, 'Capstone blocker review', 'Review deployment, report performance, and auth blockers with the cohort.', timestamptz '2026-05-20 09:00:00+07', timestamptz '2026-05-20 10:30:00+07'),
        ('90000000-0000-4000-8000-000000001502'::uuid, 'ahboy5518@gmail.com', rest_assessment_id, 'REST API grading window', 'Finish grading late and resubmitted REST API assignments.', timestamptz '2026-05-12 09:00:00+07', timestamptz '2026-05-12 11:30:00+07'),
        ('90000000-0000-4000-8000-000000001503'::uuid, 'dara.sok@student.hrdroom.test', capstone_assessment_id, 'Capstone checkpoint due', 'Submit checkpoint branch, README, and demo video.', timestamptz '2026-05-27 20:00:00+07', timestamptz '2026-05-27 23:59:00+07'),
        ('90000000-0000-4000-8000-000000001504'::uuid, 'sophea.kim@student.hrdroom.test', web_assessment_id, 'Accessibility audit work block', 'Prepare keyboard navigation and contrast fixes.', timestamptz '2026-05-31 19:00:00+07', timestamptz '2026-05-31 21:00:00+07'),
        ('90000000-0000-4000-8000-000000001505'::uuid, 'malin.chan@student.hrdroom.test', capstone_assessment_id, 'Query optimization review', 'Bring EXPLAIN ANALYZE output for report queries.', timestamptz '2026-05-21 14:00:00+07', timestamptz '2026-05-21 15:00:00+07')
    )
    INSERT INTO calendar_events (
        calendar_event_id, title, description, start_at, end_at, user_id, assessment_id
    )
    SELECT r.calendar_event_id, r.title, r.description, r.start_at, r.end_at, u.user_id, r.assessment_id
    FROM rows r
    JOIN users u ON lower(u.email) = lower(r.user_email)
    ON CONFLICT (calendar_event_id) DO UPDATE
    SET title = EXCLUDED.title,
        description = EXCLUDED.description,
        start_at = EXCLUDED.start_at,
        end_at = EXCLUDED.end_at,
        user_id = EXCLUDED.user_id,
        assessment_id = EXCLUDED.assessment_id,
        updated_at = current_timestamp;

    SELECT EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = 'public'
          AND table_name = 'reports'
          AND column_name = 'classroom_id'
    ) INTO has_report_classroom_column;

    IF has_report_classroom_column THEN
        EXECUTE $reports_with_classroom$
            INSERT INTO reports (
                report_id, title, report_type, report_data, start_date, end_date,
                generated_at, is_deleted, user_id, assessment_id, classroom_id, subject_id
            )
            VALUES
            (
                '91000000-0000-4000-8000-000000001601',
                'REST API Design Sprint - PP Class',
                'ASSESSMENT',
                jsonb_build_object(
                    'reportTitle', 'REST API Design Sprint - PP Class',
                    'reportType', 'TASK_BASED',
                    'viewingLabel', 'Assessment Performance',
                    'classroom', jsonb_build_object('classroomId', $3::text, 'className', 'Phnom Penh Full Stack 2026'),
                    'period', jsonb_build_object('startDate', '2026-05-02', 'endDate', '2026-05-12', 'month', 'May', 'year', 2026),
                    'summary', jsonb_build_object('totalStudents', 8, 'totalSubmitted', 7, 'totalSubmissionRate', 88, 'averageScore', 82, 'onTime', 5, 'late', 1, 'missing', 1),
                    'scoreDistribution', jsonb_build_object('data', jsonb_build_array(
                        jsonb_build_object('range', '90-100', 'count', 2),
                        jsonb_build_object('range', '80-89', 'count', 2),
                        jsonb_build_object('range', '70-79', 'count', 1),
                        jsonb_build_object('range', '60-69', 'count', 1),
                        jsonb_build_object('range', '60>', 'count', 0)
                    )),
                    'topPerformers', jsonb_build_object('data', jsonb_build_array(
                        jsonb_build_object('studentName', 'Dara Sok', 'score', 94, 'rank', 1),
                        jsonb_build_object('studentName', 'Vicheka Heng', 'score', 91, 'rank', 2),
                        jsonb_build_object('studentName', 'Sophea Kim', 'score', 88, 'rank', 3)
                    )),
                    'atRiskStudents', jsonb_build_object('data', jsonb_build_array(
                        jsonb_build_object('studentName', 'Ratha Tep', 'score', 66, 'riskLevel', 'MEDIUM'),
                        jsonb_build_object('studentName', 'Mony Chea', 'status', 'MISSING', 'riskLevel', 'HIGH')
                    ))
                ),
                timestamptz '2026-05-02 00:00:00+07',
                timestamptz '2026-05-12 23:59:59+07',
                timestamptz '2026-05-12 11:15:00+07',
                false,
                $1,
                $2,
                $3,
                $4
            ),
            (
                '91000000-0000-4000-8000-000000001602',
                'Spring Boot Capstone - All Classes Overview',
                'CLASS',
                jsonb_build_object(
                    'reportTitle', 'Spring Boot Capstone - All Classes Overview',
                    'reportType', 'CLASS_BASED',
                    'viewingLabel', 'All Classes Overview',
                    'period', jsonb_build_object('startDate', '2026-05-13', 'endDate', '2026-05-27', 'month', 'May', 'year', 2026),
                    'summary', jsonb_build_object('totalStudents', 8, 'totalSubmissions', 5, 'submissionRate', 63, 'averageScore', 0, 'onTime', 3, 'late', 1, 'pending', 1),
                    'scoreAnalysis', jsonb_build_object('data', jsonb_build_array(
                        jsonb_build_object('classroomId', $3::text, 'className', 'Phnom Penh Full Stack 2026', 'averageScore', 0, 'submissionBreakdown', 2),
                        jsonb_build_object('classroomId', $5::text, 'className', 'Siem Reap Full Stack 2026', 'averageScore', 0, 'submissionBreakdown', 2),
                        jsonb_build_object('classroomId', $6::text, 'className', 'Remote Evening Cohort', 'averageScore', 0, 'submissionBreakdown', 1)
                    ))
                ),
                timestamptz '2026-05-13 00:00:00+07',
                timestamptz '2026-05-27 23:59:59+07',
                timestamptz '2026-05-20 10:45:00+07',
                false,
                $1,
                NULL,
                $3,
                $8
            ),
            (
                '91000000-0000-4000-8000-000000001603',
                'Database Indexing Lab - SR Class',
                'ASSESSMENT',
                jsonb_build_object(
                    'reportTitle', 'Database Indexing Lab - SR Class',
                    'reportType', 'TASK_BASED',
                    'viewingLabel', 'Assessment Performance',
                    'classroom', jsonb_build_object('classroomId', $5::text, 'className', 'Siem Reap Full Stack 2026'),
                    'summary', jsonb_build_object('totalStudents', 4, 'totalSubmitted', 4, 'totalSubmissionRate', 100, 'averageScore', 79, 'onTime', 3, 'late', 1, 'missing', 0)
                ),
                timestamptz '2026-04-28 00:00:00+07',
                timestamptz '2026-05-08 23:59:59+07',
                timestamptz '2026-05-08 11:30:00+07',
                false,
                $1,
                $9,
                $5,
                $10
            )
            ON CONFLICT (report_id) DO UPDATE
            SET title = EXCLUDED.title,
                report_type = EXCLUDED.report_type,
                report_data = EXCLUDED.report_data,
                start_date = EXCLUDED.start_date,
                end_date = EXCLUDED.end_date,
                generated_at = EXCLUDED.generated_at,
                is_deleted = false,
                user_id = EXCLUDED.user_id,
                assessment_id = EXCLUDED.assessment_id,
                classroom_id = EXCLUDED.classroom_id,
                subject_id = EXCLUDED.subject_id
        $reports_with_classroom$
        USING teacher_id, rest_assessment_id, pp_class_id, java_subject_id, sr_class_id, remote_class_id,
              capstone_assessment_id, spring_subject_id, database_assessment_id, database_subject_id;
    ELSE
        EXECUTE $reports_without_classroom$
            INSERT INTO reports (
                report_id, title, report_type, report_data, start_date, end_date,
                generated_at, is_deleted, user_id, assessment_id, subject_id
            )
            VALUES
            (
                '91000000-0000-4000-8000-000000001601',
                'REST API Design Sprint - PP Class',
                'ASSESSMENT',
                jsonb_build_object('reportTitle', 'REST API Design Sprint - PP Class', 'reportType', 'TASK_BASED', 'summary', jsonb_build_object('totalStudents', 8, 'totalSubmitted', 7, 'averageScore', 82)),
                timestamptz '2026-05-02 00:00:00+07',
                timestamptz '2026-05-12 23:59:59+07',
                timestamptz '2026-05-12 11:15:00+07',
                false,
                $1,
                $2,
                $3
            ),
            (
                '91000000-0000-4000-8000-000000001602',
                'Spring Boot Capstone - All Classes Overview',
                'CLASS',
                jsonb_build_object('reportTitle', 'Spring Boot Capstone - All Classes Overview', 'reportType', 'CLASS_BASED', 'summary', jsonb_build_object('totalStudents', 8, 'totalSubmissions', 5, 'submissionRate', 63)),
                timestamptz '2026-05-13 00:00:00+07',
                timestamptz '2026-05-27 23:59:59+07',
                timestamptz '2026-05-20 10:45:00+07',
                false,
                $1,
                NULL,
                $5
            ),
            (
                '91000000-0000-4000-8000-000000001603',
                'Database Indexing Lab - SR Class',
                'ASSESSMENT',
                jsonb_build_object('reportTitle', 'Database Indexing Lab - SR Class', 'reportType', 'TASK_BASED', 'summary', jsonb_build_object('totalStudents', 4, 'totalSubmitted', 4, 'averageScore', 79)),
                timestamptz '2026-04-28 00:00:00+07',
                timestamptz '2026-05-08 23:59:59+07',
                timestamptz '2026-05-08 11:30:00+07',
                false,
                $1,
                $6,
                $7
            )
            ON CONFLICT (report_id) DO UPDATE
            SET title = EXCLUDED.title,
                report_type = EXCLUDED.report_type,
                report_data = EXCLUDED.report_data,
                start_date = EXCLUDED.start_date,
                end_date = EXCLUDED.end_date,
                generated_at = EXCLUDED.generated_at,
                is_deleted = false,
                user_id = EXCLUDED.user_id,
                assessment_id = EXCLUDED.assessment_id,
                subject_id = EXCLUDED.subject_id
        $reports_without_classroom$
        USING teacher_id, rest_assessment_id, java_subject_id, capstone_assessment_id,
              spring_subject_id, database_assessment_id, database_subject_id;
    END IF;

    INSERT INTO report_classrooms (report_id, classroom_id) VALUES
        ('91000000-0000-4000-8000-000000001601', pp_class_id),
        ('91000000-0000-4000-8000-000000001602', pp_class_id),
        ('91000000-0000-4000-8000-000000001602', sr_class_id),
        ('91000000-0000-4000-8000-000000001602', remote_class_id),
        ('91000000-0000-4000-8000-000000001603', sr_class_id)
    ON CONFLICT (report_id, classroom_id) DO NOTHING;

    WITH rows (user_activity_log_id, user_email, action_type, metadata, created_at) AS (
        VALUES
        ('92000000-0000-4000-8000-000000001701'::uuid, 'dara.sok@student.hrdroom.test', 'START_ASSESSMENT_SESSION', jsonb_build_object('assessmentId', rest_assessment_id, 'assessmentTitle', 'REST API Design Sprint'), timestamptz '2026-05-04 19:00:00+07'),
        ('92000000-0000-4000-8000-000000001702'::uuid, 'dara.sok@student.hrdroom.test', 'END_ASSESSMENT_SESSION', jsonb_build_object('assessmentId', rest_assessment_id, 'durationMinutes', 135), timestamptz '2026-05-04 21:15:00+07'),
        ('92000000-0000-4000-8000-000000001703'::uuid, 'dara.sok@student.hrdroom.test', 'SUBMIT_ASSESSMENT', jsonb_build_object('assessmentId', rest_assessment_id, 'submissionId', '86000000-0000-4000-8000-000000000501'), timestamptz '2026-05-09 21:34:00+07'),
        ('92000000-0000-4000-8000-000000001704'::uuid, 'ahboy5518@gmail.com', 'JOIN_MEETING', jsonb_build_object('assessmentId', capstone_assessment_id, 'roomTitle', 'Capstone Checkpoint Help Room'), timestamptz '2026-05-20 09:00:00+07'),
        ('92000000-0000-4000-8000-000000001705'::uuid, 'malin.chan@student.hrdroom.test', 'JOIN_MEETING', jsonb_build_object('assessmentId', capstone_assessment_id, 'roomTitle', 'Capstone Checkpoint Help Room'), timestamptz '2026-05-20 09:06:00+07'),
        ('92000000-0000-4000-8000-000000001706'::uuid, 'ratha.tep@student.hrdroom.test', 'LEAVE_MEETING', jsonb_build_object('assessmentId', rest_assessment_id, 'roomTitle', 'REST API Review Room'), timestamptz '2026-05-12 11:15:00+07')
    )
    INSERT INTO user_activity_logs (user_activity_log_id, action_type, metadata, created_at, user_id)
    SELECT r.user_activity_log_id, r.action_type::activity_action_type_enum, r.metadata, r.created_at, u.user_id
    FROM rows r
    JOIN users u ON lower(u.email) = lower(r.user_email)
    ON CONFLICT (user_activity_log_id) DO UPDATE
    SET action_type = EXCLUDED.action_type,
        metadata = EXCLUDED.metadata,
        created_at = EXCLUDED.created_at,
        user_id = EXCLUDED.user_id;
END $$;

COMMIT;

SELECT 'roles' AS table_name, count(*) FROM roles
UNION ALL SELECT 'users', count(*) FROM users
UNION ALL SELECT 'subjects', count(*) FROM subjects
UNION ALL SELECT 'subject_details', count(*) FROM subject_details
UNION ALL SELECT 'assessments', count(*) FROM assessments
UNION ALL SELECT 'assessment_assigns', count(*) FROM assessment_assigns
UNION ALL SELECT 'assessment_resources', count(*) FROM assessment_resources
UNION ALL SELECT 'submissions', count(*) FROM submissions
UNION ALL SELECT 'submission_resources', count(*) FROM submission_resources
UNION ALL SELECT 'grades', count(*) FROM grades
UNION ALL SELECT 'work_sessions', count(*) FROM work_sessions
UNION ALL SELECT 'meeting_rooms', count(*) FROM meeting_rooms
UNION ALL SELECT 'meeting_participant_sessions', count(*) FROM meeting_participant_sessions
UNION ALL SELECT 'chat_messages', count(*) FROM chat_messages
UNION ALL SELECT 'chat_mentions', count(*) FROM chat_mentions
UNION ALL SELECT 'notifications', count(*) FROM notifications
UNION ALL SELECT 'user_notifications', count(*) FROM user_notifications
UNION ALL SELECT 'calendar_events', count(*) FROM calendar_events
UNION ALL SELECT 'reports', count(*) FROM reports
UNION ALL SELECT 'report_classrooms', count(*) FROM report_classrooms
UNION ALL SELECT 'user_activity_logs', count(*) FROM user_activity_logs
ORDER BY table_name;

