-- Clean PostgreSQL schema
-- All schema columns are defined in CREATE TABLE statements.
-- classroom_id and academic_year_id are external-service identifiers and intentionally have no local FK.

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- =========================
-- ENUM TYPES
-- =========================

CREATE TYPE gender_enum AS ENUM ('MALE', 'FEMALE');

CREATE TYPE assessment_type_enum AS ENUM (
    'ASSIGNMENT',
    'PRACTICE',
    'HOMEWORK',
    'MINI_PROJECT'
    );

CREATE TYPE assessment_status_enum AS ENUM (
    'NOT_YET',
    'IN_PROGRESS',
    'SCHEDULED',
    'CLOSED',
    'ARCHIVED'
    );


CREATE TYPE resource_type_enum AS ENUM (
    'LINK',
    'FILE'
    );

CREATE TYPE submission_status_enum AS ENUM (
    'PENDING',
    'SUBMITTED',
    'LATE',
    'GRADED',
    'RESUBMITTED'
    );

CREATE TYPE meeting_status_enum AS ENUM (
    'OPENED',
    'CLOSED'
    );

CREATE TYPE report_type_enum AS ENUM (
    'ASSESSMENT',
    'CLASS'
    );

CREATE TYPE activity_action_type_enum AS ENUM (
    'SUBMIT_ASSESSMENT',
    'START_ASSESSMENT_SESSION',
    'END_ASSESSMENT_SESSION',
    'JOIN_MEETING',
    'LEAVE_MEETING'
    );

-- =========================
-- roles
-- =========================

CREATE TABLE roles (
                       role_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                       role_name VARCHAR(60) NOT NULL,
                       description VARCHAR(255),
                       created_at TIMESTAMPTZ NOT NULL DEFAULT current_timestamp,
                       updated_at TIMESTAMPTZ NOT NULL DEFAULT current_timestamp
);

-- =========================
-- users
-- =========================

CREATE TABLE users (
                       user_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                       keycloak_user_id UUID NOT NULL,
                       username VARCHAR(100) NOT NULL,
                       first_name VARCHAR(60) NOT NULL,
                       last_name VARCHAR(60) NOT NULL,
                       email VARCHAR(255) NOT NULL UNIQUE,
                       gender gender_enum,
                       dob DATE,
                       address TEXT,
                       profile_image TEXT,
                       is_verified BOOLEAN NOT NULL DEFAULT false,
                       last_login_at TIMESTAMPTZ NOT NULL,
                       is_deleted BOOLEAN NOT NULL DEFAULT false,
                       time_zone TEXT NOT NULL,
                       created_at TIMESTAMPTZ NOT NULL DEFAULT current_timestamp,
                       updated_at TIMESTAMPTZ NOT NULL DEFAULT current_timestamp,
                       role_id UUID NOT NULL,
                       classroom_id UUID,
                       academic_year_id UUID,

                       CONSTRAINT fk_users_role
                           FOREIGN KEY (role_id)
                               REFERENCES roles(role_id)
);

-- =========================
-- subjects
-- =========================

CREATE TABLE subjects (
                          subject_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                          subject_name VARCHAR(60) NOT NULL,
                          description VARCHAR(255),
                          is_deleted BOOLEAN NOT NULL DEFAULT false,
                          created_at TIMESTAMPTZ NOT NULL DEFAULT current_timestamp,
                          updated_at TIMESTAMPTZ NOT NULL DEFAULT current_timestamp
);

-- =========================
-- assessments
-- =========================

CREATE TABLE assessments (
                             assessment_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                             title VARCHAR(255) NOT NULL,
                             grading_rubric VARCHAR(255),
                             description TEXT,
                             max_score INTEGER,
                             assessment_type assessment_type_enum NOT NULL,
                             status assessment_status_enum NOT NULL,
                             start_at TIMESTAMPTZ NOT NULL,
                             due_at TIMESTAMPTZ NOT NULL,
                             required_daily_minutes INTEGER,
                             allow_late_submissions BOOLEAN NOT NULL,
                             created_time_zone TEXT NOT NULL,
                             is_deleted BOOLEAN NOT NULL DEFAULT false,
                             created_at TIMESTAMPTZ NOT NULL DEFAULT current_timestamp,
                             updated_at TIMESTAMPTZ NOT NULL DEFAULT current_timestamp,
                             user_id UUID NOT NULL,
                             subject_id UUID NOT NULL,

                             CONSTRAINT fk_assessments_user
                                 FOREIGN KEY (user_id)
                                     REFERENCES users(user_id),

                             CONSTRAINT fk_assessments_subject
                                 FOREIGN KEY (subject_id)
                                     REFERENCES subjects(subject_id)
);

-- =========================
-- assessment_resources
-- =========================

CREATE TABLE assessment_resources (
                                      assessment_resource_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                      file_name VARCHAR(255) NOT NULL,
                                      resources_url TEXT NOT NULL,
                                      mime_type VARCHAR(100) NOT NULL,
                                      file_size_bytes BIGINT,
                                      resource_type resource_type_enum NOT NULL,
                                      updated_at TIMESTAMPTZ NOT NULL DEFAULT current_timestamp,
                                      created_at TIMESTAMPTZ NOT NULL DEFAULT current_timestamp,
                                      assessment_id UUID NOT NULL,

                                      CONSTRAINT fk_assessment_resources_assessment
                                          FOREIGN KEY (assessment_id)
                                              REFERENCES assessments(assessment_id)
);

-- =========================
-- assessment_assigns
-- =========================

CREATE TABLE assessment_assigns (
                                    assessment_assign_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                    assigned_at TIMESTAMPTZ NOT NULL DEFAULT current_timestamp,
                                    classroom_id UUID NOT NULL,
                                    assessment_id UUID NOT NULL,

                                    CONSTRAINT fk_assessment_assigns_assessment
                                        FOREIGN KEY (assessment_id)
                                            REFERENCES assessments(assessment_id)
);

-- classroom_id references an external classroom service.

-- =========================
-- work_sessions
-- =========================

CREATE TABLE work_sessions (
                               work_session_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                               started_at TIMESTAMPTZ NOT NULL,
                               ended_at TIMESTAMPTZ,
                               user_id UUID NOT NULL,
                               assessment_id UUID NOT NULL,

                               CONSTRAINT fk_work_sessions_user
                                   FOREIGN KEY (user_id)
                                       REFERENCES users(user_id),

                               CONSTRAINT fk_work_sessions_assessment
                                   FOREIGN KEY (assessment_id)
                                       REFERENCES assessments(assessment_id)
);

-- =========================
-- submissions
-- =========================

CREATE TABLE submissions (
                             submission_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                             status submission_status_enum NOT NULL,
                             is_resubmission BOOLEAN NOT NULL DEFAULT false,
                             submitted_at TIMESTAMPTZ NOT NULL,
                             student_notes TEXT,
                             is_deleted BOOLEAN NOT NULL DEFAULT false,
                             updated_at TIMESTAMPTZ NOT NULL DEFAULT current_timestamp,
                             user_id UUID NOT NULL,
                             assessment_id UUID NOT NULL,

                             CONSTRAINT fk_submissions_user
                                 FOREIGN KEY (user_id)
                                     REFERENCES users(user_id),

                             CONSTRAINT fk_submissions_assessment
                                 FOREIGN KEY (assessment_id)
                                     REFERENCES assessments(assessment_id)
);

-- =========================
-- submission_resources
-- =========================

CREATE TABLE submission_resources (
                                      submission_resource_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                      file_name VARCHAR(255) NOT NULL,
                                      resource_url TEXT NOT NULL,
                                      mime_type VARCHAR(100) NOT NULL,
                                      file_size_bytes BIGINT,
                                      updated_at TIMESTAMPTZ NOT NULL DEFAULT current_timestamp,
                                      uploaded_at TIMESTAMPTZ NOT NULL,
                                      submission_id UUID NOT NULL,

                                      CONSTRAINT fk_submission_resources_submission
                                          FOREIGN KEY (submission_id)
                                              REFERENCES submissions(submission_id)
);

-- =========================
-- grades
-- =========================

CREATE TABLE grades (
                        grade_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                        score NUMERIC(5,2) NOT NULL,
                        feedback TEXT,
                        graded_at TIMESTAMPTZ NOT NULL,
                        submission_id UUID NOT NULL UNIQUE,
                        user_id UUID NOT NULL,

                        CONSTRAINT fk_grades_submission
                            FOREIGN KEY (submission_id)
                                REFERENCES submissions(submission_id),

                        CONSTRAINT fk_grades_user
                            FOREIGN KEY (user_id)
                                REFERENCES users(user_id)
);

-- =========================
-- meeting_rooms
-- =========================

CREATE TABLE meeting_rooms (
                               meeting_room_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                               title VARCHAR(255) NOT NULL,
                               status meeting_status_enum NOT NULL,
                               closed_at TIMESTAMPTZ,
                               created_at TIMESTAMPTZ NOT NULL DEFAULT current_timestamp,
                               assessment_id UUID NOT NULL UNIQUE,

                               CONSTRAINT fk_meeting_rooms_assessment
                                   FOREIGN KEY (assessment_id)
                                       REFERENCES assessments(assessment_id)
);

-- =========================
-- meeting_participant_sessions
-- =========================

CREATE TABLE meeting_participant_sessions (
                                              meeting_participant_session_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                              joined_at TIMESTAMPTZ NOT NULL,
                                              left_at TIMESTAMPTZ,
                                              peer_id VARCHAR(255),
                                              meeting_room_id UUID NOT NULL,
                                              user_id UUID NOT NULL,

                                              CONSTRAINT fk_meeting_participant_sessions_room
                                                  FOREIGN KEY (meeting_room_id)
                                                      REFERENCES meeting_rooms(meeting_room_id),

                                              CONSTRAINT fk_meeting_participant_sessions_user
                                                  FOREIGN KEY (user_id)
                                                      REFERENCES users(user_id)
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_meeting_participant_sessions_active_peer
    ON meeting_participant_sessions (meeting_room_id, peer_id)
    WHERE left_at IS NULL AND peer_id IS NOT NULL;

-- =========================
-- chat_messages
-- =========================

CREATE TABLE chat_messages (
                               chat_message_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                               content TEXT NOT NULL,
                               created_at TIMESTAMPTZ NOT NULL DEFAULT current_timestamp,
                               meeting_room_id UUID NOT NULL,
                               user_id UUID NOT NULL,

                               CONSTRAINT fk_chat_messages_room
                                   FOREIGN KEY (meeting_room_id)
                                       REFERENCES meeting_rooms(meeting_room_id),

                               CONSTRAINT fk_chat_messages_user
                                   FOREIGN KEY (user_id)
                                       REFERENCES users(user_id)
);

-- =========================
-- chat_mentions
-- =========================

CREATE TABLE chat_mentions (
                               chat_mention_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                               mention_at TIMESTAMPTZ NOT NULL DEFAULT current_timestamp,
                               chat_message_id UUID NOT NULL,
                               user_id UUID NOT NULL,

                               CONSTRAINT fk_chat_mentions_message
                                   FOREIGN KEY (chat_message_id)
                                       REFERENCES chat_messages(chat_message_id),

                               CONSTRAINT fk_chat_mentions_user
                                   FOREIGN KEY (user_id)
                                       REFERENCES users(user_id)
);

-- =========================
-- notifications
-- =========================

CREATE TABLE notifications (
                               notification_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                               title VARCHAR(200) NOT NULL,
                               content TEXT NOT NULL,
                               type VARCHAR(50) NOT NULL,
                               created_at TIMESTAMPTZ NOT NULL DEFAULT current_timestamp
);

-- =========================
-- user_notifications
-- =========================

CREATE TABLE user_notifications (
                                    user_notification_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                    is_read BOOLEAN NOT NULL DEFAULT false,
                                    read_at TIMESTAMPTZ,
                                    created_at TIMESTAMPTZ NOT NULL DEFAULT current_timestamp,
                                    user_id UUID NOT NULL,
                                    notification_id UUID NOT NULL,

                                    CONSTRAINT fk_user_notifications_user
                                        FOREIGN KEY (user_id)
                                            REFERENCES users(user_id),

                                    CONSTRAINT fk_user_notifications_notification
                                        FOREIGN KEY (notification_id)
                                            REFERENCES notifications(notification_id)
);

-- =========================
-- event_categories
-- =========================

CREATE TABLE event_categories (
                                  category_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                  name VARCHAR(100) NOT NULL,
                                  color_code VARCHAR(7),
                                  user_id UUID NOT NULL,
                                  created_at TIMESTAMPTZ NOT NULL DEFAULT current_timestamp,
                                  updated_at TIMESTAMPTZ NOT NULL DEFAULT current_timestamp,

                                  CONSTRAINT fk_event_categories_user
                                      FOREIGN KEY (user_id)
                                          REFERENCES users(user_id)
);

-- =========================
-- calendar_events
-- =========================

CREATE TABLE calendar_events (
                                 calendar_event_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                 title VARCHAR(100) NOT NULL,
                                 description TEXT,
                                 start_at TIMESTAMPTZ NOT NULL,
                                 end_at TIMESTAMPTZ NOT NULL,
                                 updated_at TIMESTAMPTZ NOT NULL DEFAULT current_timestamp,
                                 created_at TIMESTAMPTZ NOT NULL DEFAULT current_timestamp,
                                 user_id UUID NOT NULL,
                                 assessment_id UUID,
                                 category_id UUID,

                                 CONSTRAINT fk_calendar_events_user
                                     FOREIGN KEY (user_id)
                                         REFERENCES users(user_id),

                                 CONSTRAINT fk_calendar_events_assessment
                                     FOREIGN KEY (assessment_id)
                                         REFERENCES assessments(assessment_id),

                                 CONSTRAINT fk_calendar_events_category
                                     FOREIGN KEY (category_id)
                                         REFERENCES event_categories(category_id)
);

-- =========================
-- reports
-- =========================

CREATE TABLE reports (
                         report_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                         title VARCHAR(150) NOT NULL,
                         report_type report_type_enum NOT NULL,
                         report_data JSONB NOT NULL,
                         start_date TIMESTAMPTZ NOT NULL,
                         end_date TIMESTAMPTZ NOT NULL,
                         generated_at TIMESTAMPTZ NOT NULL,
                         is_deleted BOOLEAN NOT NULL DEFAULT false,
                         user_id UUID NOT NULL,
                         assessment_id UUID,
                         classroom_id UUID NOT NULL,
                         subject_id UUID,

                         CONSTRAINT fk_reports_user
                             FOREIGN KEY (user_id)
                                 REFERENCES users(user_id),

                         CONSTRAINT fk_reports_assessment
                             FOREIGN KEY (assessment_id)
                                 REFERENCES assessments(assessment_id),

                         CONSTRAINT fk_reports_subject
                             FOREIGN KEY (subject_id)
                                 REFERENCES subjects(subject_id),

                         CONSTRAINT chk_reports_assessment_by_type
                             CHECK (
                                 (report_type = 'ASSESSMENT' AND assessment_id IS NOT NULL AND subject_id IS NOT NULL) OR
                                 (report_type = 'CLASS'      AND assessment_id IS NULL)
                                 )
);

CREATE TABLE report_classrooms (
                                   report_id    UUID NOT NULL,
                                   classroom_id UUID NOT NULL,
                                   PRIMARY KEY (report_id, classroom_id),

                                   CONSTRAINT fk_report_classrooms_report
                                       FOREIGN KEY (report_id) REFERENCES reports(report_id) ON DELETE CASCADE
);

-- =========================
-- user_activity_logs
-- =========================

CREATE TABLE user_activity_logs (
                                    user_activity_log_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                    action_type activity_action_type_enum NOT NULL,
                                    metadata JSONB,
                                    created_at TIMESTAMPTZ NOT NULL DEFAULT current_timestamp,
                                    user_id UUID NOT NULL,

                                    CONSTRAINT fk_user_activity_logs_user
                                        FOREIGN KEY (user_id)
                                            REFERENCES users(user_id)
);

-- =========================
-- subject_details
-- =========================

CREATE TABLE subject_details (
                                 subject_detail_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                 subject_id UUID NOT NULL,
                                 user_id UUID NOT NULL,

                                 CONSTRAINT fk_subject_details_subject
                                     FOREIGN KEY (subject_id)
                                         REFERENCES subjects(subject_id),

                                 CONSTRAINT fk_subject_details_user
                                     FOREIGN KEY (user_id)
                                         REFERENCES users(user_id)
);

CREATE OR REPLACE VIEW chat_message_view AS
SELECT
    cm.chat_message_id,
    cm.content,
    sender.user_id as sender_user_id,
    sender.username as sender_username,
    sender.first_name AS sender_first_name,
    sender.last_name AS sender_last_name,
    sender.profile_image AS sender_profile_image,

    cm.meeting_room_id,
    cm.created_at

FROM chat_messages cm
         JOIN users sender
              ON sender.user_id = cm.user_id ;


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


ALTER TABLE reports
    DROP COLUMN classroom_id;

ALTER TABLE reports
    ALTER COLUMN subject_id DROP NOT NULL;
-- classroom_id references an external classroom service.

CREATE TYPE notification_type_enum AS ENUM (
    'ASSESSMENT_ASSIGNED',
    'ASSESSMENT_DUE',
    'SUBMISSION_GRADED',
    'MEETING_STARTED',
    'MENTION'
    );

ALTER TABLE notifications
    ALTER COLUMN type TYPE notification_type_enum
        USING type::notification_type_enum;

ALTER TABLE work_sessions
    ADD COLUMN submission_id UUID,
    ADD CONSTRAINT fk_work_sessions_submission
        FOREIGN KEY (submission_id)
            REFERENCES submissions(submission_id);

ALTER TABLE submission_resources
    ADD COLUMN resource_type resource_type_enum
        NOT NULL DEFAULT 'FILE';

INSERT INTO subjects (subject_name, description)
VALUES
    ('Next.js', 'Frontend framework for building modern React web applications'),
    ('Spring Boot', 'Java backend framework for building REST APIs and web applications'),
    ('Database', 'Database concepts including SQL, PostgreSQL, and data management'),
    ('Java', 'Programming language commonly used for backend development'),
    ('React', 'JavaScript library for building user interfaces'),
    ('HTML', 'Markup language for creating web page structure'),
    ('CSS', 'Stylesheet language for designing web pages'),
    ('JavaScript', 'Programming language for interactive web development');

ALTER TABLE meeting_participant_sessions
    ADD COLUMN IF NOT EXISTS peer_id VARCHAR(255);

CREATE UNIQUE INDEX IF NOT EXISTS ux_meeting_participant_sessions_active_peer
    ON meeting_participant_sessions (meeting_room_id, peer_id)
    WHERE left_at IS NULL AND peer_id IS NOT NULL;

ALTER TABLE calendar_events ADD is_deleted BOOLEAN DEFAULT false;
ALTER TABLE event_categories ADD is_deleted BOOLEAN DEFAULT false;

ALTER TYPE notification_type_enum add value 'SUBMISSION_RECEIVED';

ALTER TABLE users
    ALTER COLUMN gender DROP NOT NULL;
