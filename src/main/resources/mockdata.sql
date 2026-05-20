-- =========================================================
-- MOCK DATA FOR REPORTS FEATURE
-- Covers: subjects, assessments, assessment_assigns, submissions,
--         grades, reports, and report_classrooms.
--
-- Assumes the following users already exist (created via Keycloak sync /
-- mockForMeetingRoom.sql). Update IDs if your environment differs.
--   Teacher: 9cae1e6b-44b9-43bc-8048-73a674a10fde
--   Students:
--     1c4b0fec-149f-44c9-a4cc-a2c7d4f384d8  Chakriya
--     d47cbd19-650b-4b0a-a901-3f1ba0d738b8  Sokpiseth
--     f2fe1c8a-28ce-40ff-b8bd-7eea921628fb  Yannvanneth
--     a0352dc1-8e61-410c-a4ec-cbdd531ffc51  StringString
--     68b454f4-851e-45e3-9d8e-0ab676b0083d  Limhai
--     6b8c6206-a530-44b8-87bf-8f5e7b2cd366  Dara
--     1006132c-0a65-4d7f-9c13-5db42d132552  Mony
--
-- Classroom IDs reference an external classroom service and are
-- not stored in this database — only their UUIDs are used.
--   PP  Class: 11111111-cccc-cccc-cccc-cccccccccc01
--   SR  Class: 11111111-cccc-cccc-cccc-cccccccccc02
--   PVH Class: 11111111-cccc-cccc-cccc-cccccccccc03
-- =========================================================


-- 1. Subject (Java)
INSERT INTO subjects (subject_id, subject_name, description, is_deleted)
VALUES (
    'a8b35aea-6041-4230-ae7e-ad9020034356',
    'Java',
    'Java programming language',
    false
)
ON CONFLICT (subject_id) DO NOTHING;


-- 2. Assessments (task-based example uses the first; class-based reports aggregate both)
INSERT INTO assessments (
    assessment_id, title, grading_rubric, description, max_score,
    assessment_type, status, start_at, due_at,
    required_daily_minutes, allow_late_submissions, created_time_zone,
    user_id, subject_id
)
VALUES
(
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbb01',
    'Java_Abstraction_001',
    'Standard rubric',
    'Abstraction homework',
    100,
    'ASSIGNMENT', 'IN_PROGRESS',
    NOW() - INTERVAL '20 days', NOW() - INTERVAL '10 days',
    60, TRUE, 'Asia/Phnom_Penh',
    '9cae1e6b-44b9-43bc-8048-73a674a10fde',
    'a8b35aea-6041-4230-ae7e-ad9020034356'
),
(
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbb02',
    'Java_Collections_Quiz',
    'Quiz rubric',
    'Quiz on Java collections',
    100,
    'PRACTICE', 'CLOSED',
    NOW() - INTERVAL '25 days', NOW() - INTERVAL '15 days',
    30, FALSE, 'Asia/Phnom_Penh',
    '9cae1e6b-44b9-43bc-8048-73a674a10fde',
    'a8b35aea-6041-4230-ae7e-ad9020034356'
)
ON CONFLICT (assessment_id) DO NOTHING;


-- 3. Assessment assignments (which classrooms got which assessments)
INSERT INTO assessment_assigns (assessment_assign_id, classroom_id, assessment_id, assigned_at)
VALUES
-- Java_Abstraction_001 -> all three classrooms
('cccccccc-cccc-cccc-cccc-cccccccccc01', '11111111-cccc-cccc-cccc-cccccccccc01', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbb01', NOW() - INTERVAL '21 days'),
('cccccccc-cccc-cccc-cccc-cccccccccc02', '11111111-cccc-cccc-cccc-cccccccccc02', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbb01', NOW() - INTERVAL '21 days'),
('cccccccc-cccc-cccc-cccc-cccccccccc03', '11111111-cccc-cccc-cccc-cccccccccc03', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbb01', NOW() - INTERVAL '21 days'),
-- Java_Collections_Quiz -> PP and SR classrooms
('cccccccc-cccc-cccc-cccc-cccccccccc04', '11111111-cccc-cccc-cccc-cccccccccc01', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbb02', NOW() - INTERVAL '26 days'),
('cccccccc-cccc-cccc-cccc-cccccccccc05', '11111111-cccc-cccc-cccc-cccccccccc02', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbb02', NOW() - INTERVAL '26 days')
ON CONFLICT (assessment_assign_id) DO NOTHING;


-- 4. Submissions for Java_Abstraction_001
-- (Chakriya / Sokpiseth / Yannvanneth / StringString = submitted on time;
--  Limhai = LATE; Dara = RESUBMITTED; Mony = no row = MISSING.)
INSERT INTO submissions (submission_id, status, is_resubmission, submitted_at, student_notes, user_id, assessment_id)
VALUES
('dddddddd-dddd-dddd-dddd-ddddddddd001', 'GRADED',      false, NOW() - INTERVAL '12 days', 'On time', '1c4b0fec-149f-44c9-a4cc-a2c7d4f384d8', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbb01'),
('dddddddd-dddd-dddd-dddd-ddddddddd002', 'GRADED',      false, NOW() - INTERVAL '12 days', 'On time', 'd47cbd19-650b-4b0a-a901-3f1ba0d738b8', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbb01'),
('dddddddd-dddd-dddd-dddd-ddddddddd003', 'GRADED',      false, NOW() - INTERVAL '11 days', 'On time', 'f2fe1c8a-28ce-40ff-b8bd-7eea921628fb', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbb01'),
('dddddddd-dddd-dddd-dddd-ddddddddd004', 'GRADED',      false, NOW() - INTERVAL '11 days', 'On time', 'a0352dc1-8e61-410c-a4ec-cbdd531ffc51', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbb01'),
('dddddddd-dddd-dddd-dddd-ddddddddd005', 'LATE',        false, NOW() - INTERVAL  '9 days', 'Late',    '68b454f4-851e-45e3-9d8e-0ab676b0083d', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbb01'),
('dddddddd-dddd-dddd-dddd-ddddddddd006', 'RESUBMITTED', true,  NOW() - INTERVAL '10 days', 'Redo',    '6b8c6206-a530-44b8-87bf-8f5e7b2cd366', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbb01')
ON CONFLICT (submission_id) DO NOTHING;

-- Submissions for Java_Collections_Quiz (only 3 of 7 students submitted)
INSERT INTO submissions (submission_id, status, is_resubmission, submitted_at, student_notes, user_id, assessment_id)
VALUES
('dddddddd-dddd-dddd-dddd-ddddddddd101', 'GRADED', false, NOW() - INTERVAL '17 days', 'On time', '1c4b0fec-149f-44c9-a4cc-a2c7d4f384d8', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbb02'),
('dddddddd-dddd-dddd-dddd-ddddddddd102', 'GRADED', false, NOW() - INTERVAL '17 days', 'On time', 'd47cbd19-650b-4b0a-a901-3f1ba0d738b8', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbb02'),
('dddddddd-dddd-dddd-dddd-ddddddddd103', 'LATE',   false, NOW() - INTERVAL '14 days', 'Late',    'f2fe1c8a-28ce-40ff-b8bd-7eea921628fb', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbb02')
ON CONFLICT (submission_id) DO NOTHING;


-- 5. Grades — spread across distribution buckets (90-100, 80-89, 70-79, 60-69, <60)
INSERT INTO grades (grade_id, score, feedback, graded_at, submission_id, user_id)
VALUES
-- Java_Abstraction_001
('eeeeeeee-eeee-eeee-eeee-eeeeeeeee001', 98.00, 'Excellent',  NOW() - INTERVAL '11 days', 'dddddddd-dddd-dddd-dddd-ddddddddd001', '1c4b0fec-149f-44c9-a4cc-a2c7d4f384d8'),
('eeeeeeee-eeee-eeee-eeee-eeeeeeeee002', 85.00, 'Good',       NOW() - INTERVAL '11 days', 'dddddddd-dddd-dddd-dddd-ddddddddd002', 'd47cbd19-650b-4b0a-a901-3f1ba0d738b8'),
('eeeeeeee-eeee-eeee-eeee-eeeeeeeee003', 76.00, 'Fair',       NOW() - INTERVAL '10 days', 'dddddddd-dddd-dddd-dddd-ddddddddd003', 'f2fe1c8a-28ce-40ff-b8bd-7eea921628fb'),
('eeeeeeee-eeee-eeee-eeee-eeeeeeeee004', 64.00, 'Ok',         NOW() - INTERVAL '10 days', 'dddddddd-dddd-dddd-dddd-ddddddddd004', 'a0352dc1-8e61-410c-a4ec-cbdd531ffc51'),
('eeeeeeee-eeee-eeee-eeee-eeeeeeeee005', 42.00, 'At risk',    NOW() - INTERVAL  '8 days', 'dddddddd-dddd-dddd-dddd-ddddddddd005', '68b454f4-851e-45e3-9d8e-0ab676b0083d'),
('eeeeeeee-eeee-eeee-eeee-eeeeeeeee006', 55.00, 'Improve',    NOW() - INTERVAL  '9 days', 'dddddddd-dddd-dddd-dddd-ddddddddd006', '6b8c6206-a530-44b8-87bf-8f5e7b2cd366'),
-- Java_Collections_Quiz
('eeeeeeee-eeee-eeee-eeee-eeeeeeeee101', 92.00, 'Excellent',  NOW() - INTERVAL '16 days', 'dddddddd-dddd-dddd-dddd-ddddddddd101', '1c4b0fec-149f-44c9-a4cc-a2c7d4f384d8'),
('eeeeeeee-eeee-eeee-eeee-eeeeeeeee102', 78.00, 'Good',       NOW() - INTERVAL '16 days', 'dddddddd-dddd-dddd-dddd-ddddddddd102', 'd47cbd19-650b-4b0a-a901-3f1ba0d738b8'),
('eeeeeeee-eeee-eeee-eeee-eeeeeeeee103', 61.00, 'Late penalty',NOW() - INTERVAL '13 days', 'dddddddd-dddd-dddd-dddd-ddddddddd103', 'f2fe1c8a-28ce-40ff-b8bd-7eea921628fb')
ON CONFLICT (grade_id) DO NOTHING;


-- 6. Pre-generated reports (so GET /api/v1/reports returns data immediately)

-- 6a. Task-based report
INSERT INTO reports (
    report_id, title, report_type, report_data,
    start_date, end_date, generated_at, is_deleted,
    user_id, assessment_id, subject_id
)
VALUES (
    'ffffffff-ffff-ffff-ffff-ffffffffff01',
    'Java_Abstraction_001',
    'ASSESSMENT',
    $${
      "reportTitle": "Java_Abstraction_001",
      "reportType": "TASK_BASED",
      "viewingLabel": "Based On Task Overview",
      "period": {"month": "March", "year": 2026, "startDate": "2026-03-01", "endDate": "2026-03-31"},
      "assessment": {
        "assessmentId": "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbb01",
        "title": "Java_Abstraction_001",
        "assessmentType": "ASSIGNMENT",
        "subjectId": "a8b35aea-6041-4230-ae7e-ad9020034356",
        "subjectName": "Java",
        "maxScore": 100
      },
      "summary": {"totalStudents": 7, "totalSubmitted": 6, "totalSubmissionRate": 86, "averageScore": 70, "onTime": 4, "late": 1, "missing": 1},
      "scoreDistribution": {
        "title": "Average views", "xLabel": "Score Range", "yLabel": "Number of Students",
        "data": [
          {"range": "90-100", "count": 1},
          {"range": "80-89",  "count": 1},
          {"range": "70-79",  "count": 1},
          {"range": "60-69",  "count": 1},
          {"range": "60>",    "count": 2}
        ]
      },
      "submissionStatus": {
        "title": "On-Time, Late, and Missing Submission", "total": 6,
        "data": [
          {"status": "onTime",  "label": "On-Time", "count": 4, "percentage": 66.67},
          {"status": "late",    "label": "Late",    "count": 1, "percentage": 16.67},
          {"status": "missing", "label": "Missing", "count": 1, "percentage": 16.67}
        ]
      },
      "topPerformers": {
        "title": "Top Performers",
        "data": [
          {"studentId": "1c4b0fec-149f-44c9-a4cc-a2c7d4f384d8", "studentName": "Chakriya",     "score": 98, "rank": 1},
          {"studentId": "d47cbd19-650b-4b0a-a901-3f1ba0d738b8", "studentName": "Sokpiseth",    "score": 85, "rank": 2},
          {"studentId": "f2fe1c8a-28ce-40ff-b8bd-7eea921628fb", "studentName": "Yannvanneth",  "score": 76, "rank": 3},
          {"studentId": "a0352dc1-8e61-410c-a4ec-cbdd531ffc51", "studentName": "StringString", "score": 64, "rank": 4},
          {"studentId": "6b8c6206-a530-44b8-87bf-8f5e7b2cd366", "studentName": "Dara",         "score": 55, "rank": 5}
        ]
      },
      "atRiskStudents": {
        "title": "At-Risk Students",
        "data": [
          {"studentId": "68b454f4-851e-45e3-9d8e-0ab676b0083d", "studentName": "Limhai", "score": 42, "riskLevel": "HIGH"},
          {"studentId": "6b8c6206-a530-44b8-87bf-8f5e7b2cd366", "studentName": "Dara",   "score": 55, "riskLevel": "MEDIUM"}
        ]
      }
    }$$::jsonb,
    '2026-03-01T00:00:00Z', '2026-03-31T23:59:59Z',
    '2026-05-08T00:00:00Z', false,
    '9cae1e6b-44b9-43bc-8048-73a674a10fde',
    'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbb01',
    'a8b35aea-6041-4230-ae7e-ad9020034356'
)
ON CONFLICT (report_id) DO NOTHING;

INSERT INTO report_classrooms (report_id, classroom_id) VALUES
('ffffffff-ffff-ffff-ffff-ffffffffff01', '11111111-cccc-cccc-cccc-cccccccccc01'),
('ffffffff-ffff-ffff-ffff-ffffffffff01', '11111111-cccc-cccc-cccc-cccccccccc02'),
('ffffffff-ffff-ffff-ffff-ffffffffff01', '11111111-cccc-cccc-cccc-cccccccccc03')
ON CONFLICT (report_id, classroom_id) DO NOTHING;


-- 6b. Class-based report
INSERT INTO reports (
    report_id, title, report_type, report_data,
    start_date, end_date, generated_at, is_deleted,
    user_id, assessment_id, subject_id
)
VALUES (
    'ffffffff-ffff-ffff-ffff-ffffffffff02',
    'All Classes Overview',
    'CLASS',
    $${
      "reportTitle": "Reports - All Classes Overview",
      "viewingLabel": "All Classes Overview",
      "period": {"month": "March", "year": 2026, "startDate": "2026-03-01", "endDate": "2026-03-31"},
      "summary": {"totalStudents": 7, "totalSubmissions": 9, "submissionRate": 89, "averageScore": 72, "onTime": 6, "late": 2, "missing": 1},
      "scoreAnalysis": {
        "title": "Score Analysis", "xLabel": "Class", "yLabel": "Score / Submission",
        "data": [
          {"classroomId": "11111111-cccc-cccc-cccc-cccccccccc01", "className": "PP Class",  "averageScore": 80, "secondAverageScore": 80, "submissionBreakdown": 3},
          {"classroomId": "11111111-cccc-cccc-cccc-cccccccccc02", "className": "SR Class",  "averageScore": 72, "secondAverageScore": 72, "submissionBreakdown": 3},
          {"classroomId": "11111111-cccc-cccc-cccc-cccccccccc03", "className": "PVH Class", "averageScore": 50, "secondAverageScore": 50, "submissionBreakdown": 3}
        ]
      },
      "classComparison": {
        "title": "Class Comparison",
        "data": [
          {"classroomId": "11111111-cccc-cccc-cccc-cccccccccc01", "className": "PP Class",  "submitted": 3, "totalStudents": 3, "onTime": 3, "late": 0, "missing": 0, "submissionRate": 100},
          {"classroomId": "11111111-cccc-cccc-cccc-cccccccccc02", "className": "SR Class",  "submitted": 3, "totalStudents": 3, "onTime": 2, "late": 1, "missing": 0, "submissionRate": 100},
          {"classroomId": "11111111-cccc-cccc-cccc-cccccccccc03", "className": "PVH Class", "submitted": 3, "totalStudents": 1, "onTime": 1, "late": 1, "missing": 1, "submissionRate": 75}
        ]
      },
      "submissionBreakdownByClass": {
        "title": "Submission Breakdown by Class", "xLabel": "Percentage", "yLabel": "Class",
        "data": [
          {"className": "PP Class",  "onTime": 100, "late": 0,  "missing": 0},
          {"className": "SR Class",  "onTime": 67,  "late": 33, "missing": 0},
          {"className": "PVH Class", "onTime": 33,  "late": 33, "missing": 33}
        ]
      }
    }$$::jsonb,
    '2026-03-01T00:00:00Z', '2026-03-31T23:59:59Z',
    '2026-05-08T00:00:00Z', false,
    '9cae1e6b-44b9-43bc-8048-73a674a10fde',
    NULL,
    'a8b35aea-6041-4230-ae7e-ad9020034356'
)
ON CONFLICT (report_id) DO NOTHING;

INSERT INTO report_classrooms (report_id, classroom_id) VALUES
('ffffffff-ffff-ffff-ffff-ffffffffff02', '11111111-cccc-cccc-cccc-cccccccccc01'),
('ffffffff-ffff-ffff-ffff-ffffffffff02', '11111111-cccc-cccc-cccc-cccccccccc02'),
('ffffffff-ffff-ffff-ffff-ffffffffff02', '11111111-cccc-cccc-cccc-cccccccccc03')
ON CONFLICT (report_id, classroom_id) DO NOTHING;



-- 7. Quick verification queries
-- SELECT report_id, title, report_type, generated_at FROM reports WHERE is_deleted = false ORDER BY generated_at DESC;
-- SELECT report_id, classroom_id FROM report_classrooms ORDER BY report_id;
-- SELECT s.status, COUNT(*) FROM submissions s WHERE s.assessment_id = 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbb01' GROUP BY s.status;
-- SELECT g.score, g.user_id FROM grades g JOIN submissions s ON s.submission_id = g.submission_id WHERE s.assessment_id = 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbb01';

SELECT * from assessments;
SELECT * from assessment_assigns;