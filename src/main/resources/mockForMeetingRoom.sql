-- =========================================================
-- MOCK DATA FOR CHAT MESSAGE + OPTIONAL MENTION TESTING
-- Using your latest existing user IDs and Java subject ID
-- =========================================================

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
           'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
           'Mock Chat Assessment',
           'Basic rubric',
           'Assessment for testing chat room',
           100,
           'ASSIGNMENT',
           'IN_PROGRESS',
           NOW(),
           NOW() + INTERVAL '7 days',
           60,
           TRUE,
           'Asia/Phnom_Penh',
           '9cae1e6b-44b9-43bc-8048-73a674a10fde',
           'a8b35aea-6041-4230-ae7e-ad9020034356'
       )
ON CONFLICT (assessment_id) DO NOTHING;


-- 2. Create mock meeting room
INSERT INTO meeting_rooms (
    meeting_room_id,
    title,
    status,
    assessment_id
)
VALUES (
           '11111111-1111-1111-1111-111111111111',
           'Mock Chat Room',
           'OPENED',
           'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa'
       )
ON CONFLICT (meeting_room_id) DO NOTHING;


-- 3. Create chat messages
INSERT INTO chat_messages (
    chat_message_id,
    content,
    meeting_room_id,
    user_id,
    created_at
)
VALUES
    (
        '22222222-2222-2222-2222-222222222221',
        'Hello everyone',
        '11111111-1111-1111-1111-111111111111',
        '9cae1e6b-44b9-43bc-8048-73a674a10fde',
        NOW() - INTERVAL '10 minutes'
    ),
    (
        '22222222-2222-2222-2222-222222222222',
        'Hello @sokpiseth please check this',
        '11111111-1111-1111-1111-111111111111',
        'd47cbd19-650b-4b0a-a901-3f1ba0d738b8',
        NOW() - INTERVAL '8 minutes'
    ),
    (
        '22222222-2222-2222-2222-222222222223',
        'Hi @yannvanneth576466 and @stringstring5494, please join the discussion',
        '11111111-1111-1111-1111-111111111111',
        'f2fe1c8a-28ce-40ff-b8bd-7eea921628fb',
        NOW() - INTERVAL '5 minutes'
    ),
    (
        '22222222-2222-2222-2222-222222222224',
        'No mention in this message',
        '11111111-1111-1111-1111-111111111111',
        '6b8c6206-a530-44b8-87bf-8f5e7b2cd366',
        NOW() - INTERVAL '2 minutes'
    )
ON CONFLICT (chat_message_id) DO NOTHING;


-- 4. Create chat mentions
INSERT INTO chat_mentions (
    chat_mention_id,
    chat_message_id,
    user_id,
    mention_at
)
VALUES
    (
        '33333333-3333-3333-3333-333333333331',
        '22222222-2222-2222-2222-222222222222',
        'f2fe1c8a-28ce-40ff-b8bd-7eea921628fb',
        NOW() - INTERVAL '8 minutes'
    ),
    (
        '33333333-3333-3333-3333-333333333332',
        '22222222-2222-2222-2222-222222222223',
        '6b8c6206-a530-44b8-87bf-8f5e7b2cd366',
        NOW() - INTERVAL '5 minutes'
    ),
    (
        '33333333-3333-3333-3333-333333333333',
        '22222222-2222-2222-2222-222222222223',
        'a0352dc1-8e61-410c-a4ec-cbdd531ffc51',
        NOW() - INTERVAL '5 minutes'
    )
ON CONFLICT (chat_mention_id) DO NOTHING;


-- 5. Create chat message view
CREATE OR REPLACE VIEW chat_message_view AS
SELECT
    cm.chat_message_id,
    cm.content,
    sender.username AS sender_username,
    sender.first_name AS sender_first_name,
    sender.last_name AS sender_last_name,
    sender.profile_image AS sender_profile_image,
    cm.meeting_room_id,
    cm.created_at
FROM chat_messages cm
         JOIN users sender
              ON sender.user_id = cm.user_id;


-- 6. Create mention user view
CREATE OR REPLACE VIEW chat_mention_user_view AS
SELECT
    cmt.chat_message_id,
    mentioned.user_id,
    mentioned.username,
    mentioned.first_name,
    mentioned.last_name,
    mentioned.profile_image AS profile_image_url
FROM chat_mentions cmt
         JOIN users mentioned
              ON mentioned.user_id = cmt.user_id;




-- =========================================================
-- MOCK DATA: CHAT PARTICIPANTS
-- Table: meeting_participant_sessions
-- Room ID: 11111111-1111-1111-1111-111111111111
-- =========================================================

INSERT INTO meeting_participant_sessions (
    meeting_participant_session_id,
    joined_at,
    left_at,
    meeting_room_id,
    user_id
)
VALUES
    (
        '44444444-4444-4444-4444-444444444441',
        NOW() - INTERVAL '30 minutes',
        NULL,
        '11111111-1111-1111-1111-111111111111',
        '9cae1e6b-44b9-43bc-8048-73a674a10fde'
    ),
    (
        '44444444-4444-4444-4444-444444444442',
        NOW() - INTERVAL '28 minutes',
        NULL,
        '11111111-1111-1111-1111-111111111111',
        '1c4b0fec-149f-44c9-a4cc-a2c7d4f384d8'
    ),
    (
        '44444444-4444-4444-4444-444444444443',
        NOW() - INTERVAL '25 minutes',
        NULL,
        '11111111-1111-1111-1111-111111111111',
        'd47cbd19-650b-4b0a-a901-3f1ba0d738b8'
    ),
    (
        '44444444-4444-4444-4444-444444444444',
        NOW() - INTERVAL '20 minutes',
        NULL,
        '11111111-1111-1111-1111-111111111111',
        'f2fe1c8a-28ce-40ff-b8bd-7eea921628fb'
    ),
    (
        '44444444-4444-4444-4444-444444444445',
        NOW() - INTERVAL '18 minutes',
        NULL,
        '11111111-1111-1111-1111-111111111111',
        'a0352dc1-8e61-410c-a4ec-cbdd531ffc51'
    ),
    (
        '44444444-4444-4444-4444-444444444446',
        NOW() - INTERVAL '15 minutes',
        NULL,
        '11111111-1111-1111-1111-111111111111',
        '68b454f4-851e-45e3-9d8e-0ab676b0083d'
    ),
    (
        '44444444-4444-4444-4444-444444444447',
        NOW() - INTERVAL '12 minutes',
        NULL,
        '11111111-1111-1111-1111-111111111111',
        '6b8c6206-a530-44b8-87bf-8f5e7b2cd366'
    ),
    (
        '44444444-4444-4444-4444-444444444448',
        NOW() - INTERVAL '10 minutes',
        NULL,
        '11111111-1111-1111-1111-111111111111',
        '1006132c-0a65-4d7f-9c13-5db42d132552'
    )
ON CONFLICT (meeting_participant_session_id) DO NOTHING;
-- 7. Test chat messages
SELECT *
FROM chat_message_view
WHERE meeting_room_id = '11111111-1111-1111-1111-111111111111'
ORDER BY created_at DESC;


-- 8. Test mention users
SELECT *
FROM chat_mention_user_view
WHERE chat_message_id = '22222222-2222-2222-2222-222222222223';