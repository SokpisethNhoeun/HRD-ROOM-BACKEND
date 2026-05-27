--role no truncate
TRUNCATE TABLE
    users,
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

SELECT * from subjects