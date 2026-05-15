-- =========================
-- Mock data for assessment, room, participants, and chat messages
-- Based on your current table structure
-- =========================

-- 1. Create mock assessment
INSERT INTO assessments (
    assessment_id,
    title,
    grading_rubric,
    description,
    max_score,
    assessment_type,
    status,
    start_at,
    due_at,
    required_daily_minutes,
    allow_late_submissions,
    created_time_zone,
    user_id,
    subject_id
)
VALUES (
           '20000000-0000-0000-0000-000000000001',
           'Database Chat Discussion Assessment',
           'Check SQL schema, foreign keys, and chat feature',
           'Mock assessment for testing meeting room and chat messages.',
           100,
           'ASSIGNMENT',
           'IN_PROGRESS',
           current_timestamp,
           current_timestamp + interval '7 days',
           30,
           true,
           'Asia/Phnom_Penh',
           '228b2936-9db1-430b-9809-4a69c6b25e29',
           '46eeaa74-d49d-4ab5-b248-88a77086a142'
       )
ON CONFLICT (assessment_id) DO NOTHING;


-- 2. Create meeting room
INSERT INTO meeting_rooms (
    meeting_room_id,
    title,
    status,
    closed_at,
    assessment_id
)
VALUES (
           '30000000-0000-0000-0000-000000000001',
           'Database Assessment Discussion Room',
           'OPENED',
           NULL,
           '20000000-0000-0000-0000-000000000001'
       )
ON CONFLICT (meeting_room_id) DO NOTHING;


-- 3. Add meeting participants
INSERT INTO meeting_participant_sessions (
    meeting_participant_session_id,
    joined_at,
    left_at,
    meeting_room_id,
    user_id
)
VALUES
    (
        gen_random_uuid(),
        current_timestamp,
        NULL,
        '30000000-0000-0000-0000-000000000001',
        '228b2936-9db1-430b-9809-4a69c6b25e29'
    ),
    (
        gen_random_uuid(),
        current_timestamp + interval '1 minute',
        NULL,
        '30000000-0000-0000-0000-000000000001',
        'd480192b-3902-4fc5-90f0-0885fbdea434'
    ),
    (
        gen_random_uuid(),
        current_timestamp + interval '2 minutes',
        NULL,
        '30000000-0000-0000-0000-000000000001',
        '850c19ec-b993-4b3d-98c9-4b9f1ed92435'
    ),
    (
        gen_random_uuid(),
        current_timestamp + interval '3 minutes',
        NULL,
        '30000000-0000-0000-0000-000000000001',
        '00c5e72e-4c84-4ea3-af3b-a2bb11813d54'
    ),
    (
        gen_random_uuid(),
        current_timestamp + interval '4 minutes',
        NULL,
        '30000000-0000-0000-0000-000000000001',
        '5a8e751f-56c6-4666-a300-6c23faaa2ce1'
    ),
    (
        gen_random_uuid(),
        current_timestamp + interval '5 minutes',
        NULL,
        '30000000-0000-0000-0000-000000000001',
        'a6621157-6123-4de7-aea5-f8d6b8ff50b9'
    );


-- 4. Insert chat messages
INSERT INTO chat_messages (
    chat_message_id,
    content,
    created_at,
    meeting_room_id,
    user_id
)
VALUES
    (
        gen_random_uuid(),
        'Hello everyone, welcome to the Database assessment discussion room.',
        current_timestamp,
        '30000000-0000-0000-0000-000000000001',
        '228b2936-9db1-430b-9809-4a69c6b25e29'
    ),
    (
        gen_random_uuid(),
        'Hi, I have started working on the database assessment.',
        current_timestamp + interval '1 minute',
        '30000000-0000-0000-0000-000000000001',
        'd480192b-3902-4fc5-90f0-0885fbdea434'
    ),
    (
        gen_random_uuid(),
        'Do we need to include foreign keys in the SQL script?',
        current_timestamp + interval '2 minutes',
        '30000000-0000-0000-0000-000000000001',
        '850c19ec-b993-4b3d-98c9-4b9f1ed92435'
    ),
    (
        gen_random_uuid(),
        'Yes, foreign keys are required for all related tables.',
        current_timestamp + interval '3 minutes',
        '30000000-0000-0000-0000-000000000001',
        '228b2936-9db1-430b-9809-4a69c6b25e29'
    ),
    (
        gen_random_uuid(),
        'I created users, roles, subjects, and assessments already.',
        current_timestamp + interval '4 minutes',
        '30000000-0000-0000-0000-000000000001',
        '00c5e72e-4c84-4ea3-af3b-a2bb11813d54'
    ),
    (
        gen_random_uuid(),
        'Now I am testing the chat_messages API.',
        current_timestamp + interval '5 minutes',
        '30000000-0000-0000-0000-000000000001',
        '5a8e751f-56c6-4666-a300-6c23faaa2ce1'
    ),
    (
        gen_random_uuid(),
        'Make sure meeting_room_id exists before inserting chat messages.',
        current_timestamp + interval '6 minutes',
        '30000000-0000-0000-0000-000000000001',
        '228b2936-9db1-430b-9809-4a69c6b25e29'
    ),
    (
        gen_random_uuid(),
        'Okay, that fixed my foreign key error.',
        current_timestamp + interval '7 minutes',
        '30000000-0000-0000-0000-000000000001',
        'a6621157-6123-4de7-aea5-f8d6b8ff50b9'
    ),
    (
        gen_random_uuid(),
        'Can we test pagination with this room ID?',
        current_timestamp + interval '8 minutes',
        '30000000-0000-0000-0000-000000000001',
        'd480192b-3902-4fc5-90f0-0885fbdea434'
    ),
    (
        gen_random_uuid(),
        'Yes, use OFFSET and LIMIT when selecting chat messages.',
        current_timestamp + interval '9 minutes',
        '30000000-0000-0000-0000-000000000001',
        '228b2936-9db1-430b-9809-4a69c6b25e29'
    );
SELECT
    cm.chat_message_id,
    cm.content,
    cm.created_at,
    cm.meeting_room_id,
    cm.user_id
FROM chat_messages cm
WHERE cm.meeting_room_id = '30000000-0000-0000-0000-000000000001'
ORDER BY cm.created_at ASC;