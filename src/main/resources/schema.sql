CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE roles (
                       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                       name VARCHAR(50) NOT NULL UNIQUE,
                       description TEXT,
                       created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO roles (name, description)
VALUES
    ('INSTRUCTOR', 'Instructor user'),
    ('STUDENT', 'Student user');

CREATE TABLE users (
                       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                       keycloak_user_id UUID NOT NULL UNIQUE,
                       full_name VARCHAR(90) NOT NULL,
                       email VARCHAR(255) NOT NULL UNIQUE,
                       gender VARCHAR(10),
                       dob DATE,
                       address TEXT,
                       profile_image TEXT,
                       is_verified BOOLEAN DEFAULT FALSE,
                       role_id UUID NOT NULL REFERENCES roles(id),
                       created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE tasks (
                       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                       title VARCHAR(200) NOT NULL,
                       description TEXT,
                       max_score INTEGER DEFAULT 100,
                       task_type VARCHAR(50) NOT NULL,
                       status VARCHAR(50) DEFAULT 'draft',
                       required_daily_minutes INTEGER DEFAULT 60,
                       target_minutes INTEGER,
                       classroom_id UUID,
                       created_by_user_id UUID NOT NULL REFERENCES users(id),
                       start_at TIMESTAMPTZ,
                       due_at TIMESTAMPTZ,
                       created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE task_resources (
                                id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                task_id UUID NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
                                file_name VARCHAR(255),
                                resources_url TEXT NOT NULL,
                                mime_type VARCHAR(100),
                                resource_type VARCHAR(50),
                                created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE task_progresses (
                                 id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                 task_id UUID NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
                                 student_user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                 status VARCHAR(50) DEFAULT 'not_started',
                                 progress_percentage NUMERIC(5,2) DEFAULT 0,
                                 total_minutes_spent INTEGER DEFAULT 0,
                                 target_minutes INTEGER,
                                 required_daily_minutes INTEGER,
                                 started_at TIMESTAMPTZ,
                                 completed_at TIMESTAMPTZ,
                                 last_activity_at TIMESTAMPTZ,
                                 created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
                                 updated_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
                                 UNIQUE (task_id, student_user_id)
);

CREATE TABLE work_sessions (
                               id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                               task_progress_id UUID NOT NULL REFERENCES task_progresses(id) ON DELETE CASCADE,
                               started_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
                               ended_at TIMESTAMPTZ,
                               duration_minutes INTEGER DEFAULT 0,
                               status VARCHAR(50) DEFAULT 'active',
                               notes TEXT,
                               created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE submissions (
                             id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                             task_id UUID NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
                             student_user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                             content TEXT,
                             score INTEGER,
                             feedback TEXT,
                             status VARCHAR(50) DEFAULT 'submitted',
                             submitted_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
                             reviewed_at TIMESTAMPTZ,
                             created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
                             updated_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
                             UNIQUE (task_id, student_user_id)
);

CREATE TABLE submission_attachments (
                                        id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                        submission_id UUID NOT NULL REFERENCES submissions(id) ON DELETE CASCADE,
                                        file_name VARCHAR(255),
                                        file_url TEXT NOT NULL,
                                        mime_type VARCHAR(100),
                                        created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE personal_tasks (
                                id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                title VARCHAR(200) NOT NULL,
                                description TEXT,
                                start_at TIMESTAMPTZ,
                                due_at TIMESTAMPTZ,
                                is_completed BOOLEAN DEFAULT FALSE,
                                created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
                                updated_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE calendar_events (
                                 id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                 user_id UUID REFERENCES users(id) ON DELETE CASCADE,
                                 task_id UUID REFERENCES tasks(id) ON DELETE CASCADE,
                                 personal_task_id UUID REFERENCES personal_tasks(id) ON DELETE CASCADE,
                                 title VARCHAR(200) NOT NULL,
                                 description TEXT,
                                 start_at TIMESTAMPTZ NOT NULL,
                                 end_at TIMESTAMPTZ,
                                 created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
                                 updated_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE activity_logs (
                               id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                               actor_id UUID REFERENCES users(id) ON DELETE SET NULL,
                               actor_role VARCHAR(50) NOT NULL,
                               action_type VARCHAR(100) NOT NULL,
                               module_name VARCHAR(100),
                               target_table VARCHAR(100),
                               target_id UUID,
                               description TEXT,
                               ip_address VARCHAR(45),
                               user_agent TEXT,
                               created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);