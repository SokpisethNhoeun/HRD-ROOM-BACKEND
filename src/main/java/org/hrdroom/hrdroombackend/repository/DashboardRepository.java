package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mapper
public interface DashboardRepository {

    // ============================================================
    // TEACHER DASHBOARD - all scoped by caller's academic year.
    // ============================================================

    /**
     * Returns one row with keys:
     *   total_tasks         - count of assessments whose creator is in the academic year
     *   expected_count      - Σ students-per-assigned-classroom over those assessments
     *   submitted_count     - latest submissions per assigned student/task
     *   late_count          - latest submissions where submitted_at > due_at OR status = LATE
     *   at_risk_count       - students whose AVG(grades.score) on those assessments <= 49
     */
    @Select("""
        WITH ay_assessments AS (
            SELECT a.assessment_id, a.due_at
            FROM assessments a
            WHERE a.user_id = #{teacherId}
              AND a.is_deleted = false
        ),
        assigned_student_tasks AS (
            SELECT DISTINCT ta.assessment_id, ta.due_at, u.user_id
            FROM ay_assessments ta
            JOIN assessment_assigns aa ON aa.assessment_id = ta.assessment_id
            JOIN users u ON u.classroom_id = aa.classroom_id AND u.is_deleted = false
            JOIN roles r ON r.role_id = u.role_id AND lower(r.role_name) = 'student'
        ),
        latest_subs AS (
            SELECT DISTINCT ON (ast.user_id, ast.assessment_id)
                   ast.user_id, ast.assessment_id, ast.due_at,
                   s.submission_id, s.status, s.submitted_at
            FROM assigned_student_tasks ast
            JOIN submissions s ON s.user_id = ast.user_id
                              AND s.assessment_id = ast.assessment_id
                              AND s.is_deleted = false
            ORDER BY ast.user_id, ast.assessment_id, s.submitted_at DESC, s.submission_id DESC
        ),
        expected AS (
            SELECT COUNT(*) AS expected_count
            FROM assigned_student_tasks
        ),
        submitted AS (
            SELECT
                COUNT(*) AS submitted_count,
                COUNT(*) FILTER (
                    WHERE submitted_at > due_at
                       OR status = 'LATE'::submission_status_enum
                ) AS late_count
            FROM latest_subs
        ),
        at_risk AS (
            SELECT COUNT(*) AS at_risk_count
            FROM (
                SELECT ls.user_id, AVG(g.score) AS avg_score
                FROM latest_subs ls
                JOIN grades g ON g.submission_id = ls.submission_id
                GROUP BY ls.user_id
                HAVING AVG(g.score) <= 49
            ) ar
        )
        SELECT
            (SELECT COUNT(*) FROM ay_assessments)::int AS total_tasks,
            COALESCE(e.expected_count, 0)::int  AS expected_count,
            COALESCE(s.submitted_count, 0)::int AS submitted_count,
            COALESCE(s.late_count, 0)::int      AS late_count,
            COALESCE(ar.at_risk_count, 0)::int  AS at_risk_count
        FROM expected e, submitted s, at_risk ar
    """)
    Map<String, Object> findTeacherSummary(@Param("teacherId") UUID teacherId);

    /**
     * Root teacher dashboard summary. Keys:
     *   total_tasks    - all non-deleted assessments created by the teacher
     *   total_classes  - distinct classrooms assigned to those assessments
     *   active_tasks   - IN_PROGRESS assessments created by the teacher
     *   at_risk_count  - students whose average graded score on teacher assessments is <= 49
     */
    @Select("""
        WITH teacher_assessments AS (
            SELECT a.assessment_id, a.due_at
            FROM assessments a
            WHERE a.user_id = #{teacherId}
              AND a.is_deleted = false
        ),
        assigned_student_tasks AS (
            SELECT DISTINCT ta.assessment_id, ta.due_at, u.user_id
            FROM teacher_assessments ta
            JOIN assessment_assigns aa ON aa.assessment_id = ta.assessment_id
            JOIN users u ON u.classroom_id = aa.classroom_id AND u.is_deleted = false
            JOIN roles r ON r.role_id = u.role_id AND lower(r.role_name) = 'student'
        ),
        latest_subs AS (
            SELECT DISTINCT ON (ast.user_id, ast.assessment_id)
                   ast.user_id, ast.assessment_id, s.submission_id
            FROM assigned_student_tasks ast
            JOIN submissions s ON s.user_id = ast.user_id
                              AND s.assessment_id = ast.assessment_id
                              AND s.is_deleted = false
            ORDER BY ast.user_id, ast.assessment_id, s.submitted_at DESC, s.submission_id DESC
        ),
        at_risk AS (
            SELECT COUNT(*) AS at_risk_count
            FROM (
                SELECT ls.user_id, AVG(g.score) AS avg_score
                FROM latest_subs ls
                JOIN grades g ON g.submission_id = ls.submission_id
                GROUP BY ls.user_id
                HAVING AVG(g.score) <= 49
            ) ar
        )
        SELECT
            (SELECT COUNT(*) FROM teacher_assessments)::int AS total_tasks,
            (
                SELECT COUNT(DISTINCT aa.classroom_id)
                FROM assessment_assigns aa
                JOIN teacher_assessments ta ON ta.assessment_id = aa.assessment_id
            )::int AS total_classes,
            (
                SELECT COUNT(*)
                FROM assessments a
                WHERE a.user_id = #{teacherId}
                  AND a.is_deleted = false
                  AND a.status = 'IN_PROGRESS'::assessment_status_enum
            )::int AS active_tasks,
            COALESCE((SELECT at_risk_count FROM at_risk), 0)::int AS at_risk_count
    """)
    Map<String, Object> findTeacherDashboardSummaryMetrics(@Param("teacherId") UUID teacherId);

    /**
     * Weekly rate comparison for teacher root dashboard. Expected submissions are one per
     * assigned student per assessment due in the period.
     */
    @Select("""
        WITH periods AS (
            SELECT 'current'::text AS period_name,
                   #{weekStart}::timestamptz AS period_start,
                   #{weekEnd}::timestamptz AS period_end
            UNION ALL
            SELECT 'previous'::text AS period_name,
                   #{previousWeekStart}::timestamptz AS period_start,
                   #{previousWeekEnd}::timestamptz AS period_end
        ),
        period_assessments AS (
            SELECT p.period_name, p.period_end, a.assessment_id, a.due_at
            FROM periods p
            JOIN assessments a
              ON a.user_id = #{teacherId}
             AND a.is_deleted = false
             AND a.due_at >= p.period_start
             AND a.due_at < p.period_end
        ),
        expected AS (
            SELECT
                pa.period_name,
                COUNT(DISTINCT (u.user_id, pa.assessment_id))::int AS expected_count
            FROM period_assessments pa
            JOIN assessment_assigns aa ON aa.assessment_id = pa.assessment_id
            JOIN users u ON u.classroom_id = aa.classroom_id AND u.is_deleted = false
            JOIN roles r ON r.role_id = u.role_id AND lower(r.role_name) = 'student'
            GROUP BY pa.period_name
        ),
        assigned_student_tasks AS (
            SELECT DISTINCT
                pa.period_name, pa.period_end, pa.assessment_id, pa.due_at, u.user_id
            FROM period_assessments pa
            JOIN assessment_assigns aa ON aa.assessment_id = pa.assessment_id
            JOIN users u ON u.classroom_id = aa.classroom_id AND u.is_deleted = false
            JOIN roles r ON r.role_id = u.role_id AND lower(r.role_name) = 'student'
        ),
        latest_subs AS (
            SELECT DISTINCT ON (ast.period_name, ast.user_id, ast.assessment_id)
                   ast.period_name, ast.user_id, ast.assessment_id, ast.due_at,
                   s.status, s.submitted_at
            FROM assigned_student_tasks ast
            JOIN submissions s ON s.assessment_id = ast.assessment_id
                              AND s.user_id = ast.user_id
                              AND s.is_deleted = false
                              AND s.submitted_at < ast.period_end
            ORDER BY ast.period_name, ast.user_id, ast.assessment_id,
                     s.submitted_at DESC, s.submission_id DESC
        ),
        submitted AS (
            SELECT
                period_name,
                COUNT(*)::int AS submitted_count,
                COUNT(*) FILTER (
                    WHERE submitted_at > due_at
                       OR status = 'LATE'::submission_status_enum
                )::int AS late_count
            FROM latest_subs
            GROUP BY period_name
        )
        SELECT
            COALESCE((SELECT expected_count FROM expected WHERE period_name = 'current'), 0)::int AS current_expected_count,
            COALESCE((SELECT submitted_count FROM submitted WHERE period_name = 'current'), 0)::int AS current_submitted_count,
            COALESCE((SELECT late_count FROM submitted WHERE period_name = 'current'), 0)::int AS current_late_count,
            COALESCE((SELECT expected_count FROM expected WHERE period_name = 'previous'), 0)::int AS previous_expected_count,
            COALESCE((SELECT submitted_count FROM submitted WHERE period_name = 'previous'), 0)::int AS previous_submitted_count,
            COALESCE((SELECT late_count FROM submitted WHERE period_name = 'previous'), 0)::int AS previous_late_count
    """)
    Map<String, Object> findTeacherDashboardWeeklyRates(@Param("teacherId") UUID teacherId,
                                                        @Param("weekStart") Instant weekStart,
                                                        @Param("weekEnd") Instant weekEnd,
                                                        @Param("previousWeekStart") Instant previousWeekStart,
                                                        @Param("previousWeekEnd") Instant previousWeekEnd);

    /**
     * Aggregate counts that back the predefined suggested questions. One row with keys:
     *   high_gpa_students  - students whose AVG(grades.score) on AY assessments >= 85
     *   on_time_students   - distinct students with at least one on-time submission
     *   late_students      - distinct students with at least one late submission
     *   at_risk_students   - students whose AVG(grades.score) on AY assessments <= 49
     */
    @Select("""
        WITH ay_assessments AS (
            SELECT a.assessment_id, a.due_at
            FROM assessments a
            WHERE a.user_id = #{teacherId}
              AND a.is_deleted = false
        ),
        assigned_student_tasks AS (
            SELECT DISTINCT ta.assessment_id, ta.due_at, u.user_id
            FROM ay_assessments ta
            JOIN assessment_assigns aa ON aa.assessment_id = ta.assessment_id
            JOIN users u ON u.classroom_id = aa.classroom_id AND u.is_deleted = false
            JOIN roles r ON r.role_id = u.role_id AND lower(r.role_name) = 'student'
        ),
        latest_subs AS (
            SELECT DISTINCT ON (ast.user_id, ast.assessment_id)
                   ast.user_id, ast.assessment_id, ast.due_at,
                   s.submission_id, s.status, s.submitted_at
            FROM assigned_student_tasks ast
            JOIN submissions s ON s.user_id = ast.user_id
                              AND s.assessment_id = ast.assessment_id
                              AND s.is_deleted = false
            ORDER BY ast.user_id, ast.assessment_id, s.submitted_at DESC, s.submission_id DESC
        ),
        student_avg AS (
            SELECT ls.user_id, AVG(g.score) AS avg_score
            FROM latest_subs ls
            JOIN grades g ON g.submission_id = ls.submission_id
            GROUP BY ls.user_id
        ),
        student_subs AS (
            SELECT
                user_id,
                COUNT(*) FILTER (
                    WHERE submitted_at <= due_at
                      AND status != 'LATE'::submission_status_enum
                ) AS on_time_subs,
                COUNT(*) FILTER (
                    WHERE submitted_at > due_at
                       OR status = 'LATE'::submission_status_enum
                ) AS late_subs
            FROM latest_subs
            GROUP BY user_id
        )
        SELECT
            (SELECT COUNT(*) FROM student_avg  WHERE avg_score >= 85)::int AS high_gpa_students,
            (SELECT COUNT(*) FROM student_subs WHERE on_time_subs > 0)::int AS on_time_students,
            (SELECT COUNT(*) FROM student_subs WHERE late_subs > 0)::int    AS late_students,
            (SELECT COUNT(*) FROM student_avg  WHERE avg_score <= 49)::int  AS at_risk_students
    """)
    Map<String, Object> findTeacherSuggestionStats(@Param("teacherId") UUID teacherId);

    /**
     * Weekly trend rows for latest submissions on assessments in the academic year. Keys per row:
     *   iso_dow            - 1 (Mon) .. 7 (Sun)
     *   on_time            - submitted_at <= due_at AND status != LATE
     *   late_submission    - submitted_at > due_at OR status = LATE
     */
    @Select("""
        WITH teacher_assessments AS (
            SELECT a.assessment_id, a.due_at
            FROM assessments a
            WHERE a.user_id = #{teacherId}
              AND a.is_deleted = false
        ),
        assigned_student_tasks AS (
            SELECT DISTINCT ta.assessment_id, ta.due_at, u.user_id
            FROM teacher_assessments ta
            JOIN assessment_assigns aa ON aa.assessment_id = ta.assessment_id
            JOIN users u ON u.classroom_id = aa.classroom_id AND u.is_deleted = false
            JOIN roles r ON r.role_id = u.role_id AND lower(r.role_name) = 'student'
        ),
        latest_subs AS (
            SELECT DISTINCT ON (ast.user_id, ast.assessment_id)
                   ast.user_id, ast.assessment_id, ast.due_at,
                   s.status, s.submitted_at
            FROM assigned_student_tasks ast
            JOIN submissions s ON s.user_id = ast.user_id
                              AND s.assessment_id = ast.assessment_id
                              AND s.is_deleted = false
            ORDER BY ast.user_id, ast.assessment_id, s.submitted_at DESC, s.submission_id DESC
        )
        SELECT
            EXTRACT(ISODOW FROM submitted_at)::int AS iso_dow,
            COUNT(*) FILTER (
                WHERE submitted_at <= due_at
                  AND status != 'LATE'::submission_status_enum
            )::int AS on_time,
            COUNT(*) FILTER (
                WHERE submitted_at > due_at
                   OR status = 'LATE'::submission_status_enum
            )::int AS late_submission
        FROM latest_subs
        WHERE submitted_at >= #{weekStart}
          AND submitted_at <  #{weekEnd}
        GROUP BY EXTRACT(ISODOW FROM submitted_at)
    """)
    List<Map<String, Object>> findTeacherWeeklyTrend(@Param("teacherId") UUID teacherId,
                                                     @Param("weekStart") Instant weekStart,
                                                     @Param("weekEnd") Instant weekEnd);

    /**
     * Latest N assessments in the academic year, ORDER BY created_at DESC. Keys per row:
     *   assessment_id, task_name, classroom_id, due_at, status, submission_rate
     */
    @Select("""
        WITH ay_assessments AS (
            SELECT a.assessment_id, a.title, a.due_at, a.status, a.created_at
            FROM assessments a
            WHERE a.user_id = #{teacherId}
              AND a.is_deleted = false
        ),
        per_assessment AS (
            SELECT ta.assessment_id, ta.title, ta.due_at, ta.status, ta.created_at,
                   (
                     SELECT aa.classroom_id
                     FROM assessment_assigns aa
                     WHERE aa.assessment_id = ta.assessment_id
                     LIMIT 1
                   ) AS classroom_id,
                   COALESCE((
                     SELECT COUNT(DISTINCT u.user_id)
                     FROM assessment_assigns aa
                     JOIN users u ON u.classroom_id = aa.classroom_id AND u.is_deleted = false
                     JOIN roles r ON r.role_id = u.role_id AND lower(r.role_name) = 'student'
                     WHERE aa.assessment_id = ta.assessment_id
                   ), 0) AS expected_count,
                   COALESCE((
                     SELECT COUNT(DISTINCT s.user_id)
                     FROM submissions s
                     JOIN users u ON u.user_id = s.user_id AND u.is_deleted = false
                     JOIN roles r ON r.role_id = u.role_id AND lower(r.role_name) = 'student'
                     JOIN assessment_assigns aa ON aa.assessment_id = ta.assessment_id
                                               AND aa.classroom_id = u.classroom_id
                     WHERE s.assessment_id = ta.assessment_id
                       AND s.is_deleted = false
                   ), 0) AS submitted_count
            FROM ay_assessments ta
        )
        SELECT pa.assessment_id,
               pa.title           AS task_name,
               pa.classroom_id,
               pa.due_at,
               pa.status::text    AS status,
               CASE WHEN pa.expected_count = 0 THEN 0
                    ELSE LEAST(100, ROUND(pa.submitted_count * 100.0 / pa.expected_count)::int)
               END AS submission_rate
        FROM per_assessment pa
        ORDER BY pa.created_at DESC
        LIMIT #{limit}
    """)
    List<Map<String, Object>> findRecentTasksByAcademicYear(@Param("teacherId") UUID teacherId,
                                                            @Param("limit") int limit);

    /**
     * Latest N IN_PROGRESS assessments in the academic year, ORDER BY start_at DESC. Keys per row:
     *   assessment_id, task_name, classroom_id, start_at, due_at, status, submission_rate
     */
    @Select("""
        WITH ay_assessments AS (
            SELECT a.assessment_id, a.title, a.start_at, a.due_at, a.status, a.created_at
            FROM assessments a
            WHERE a.user_id = #{teacherId}
              AND a.is_deleted = false
              AND a.status = 'IN_PROGRESS'::assessment_status_enum
        ),
        per_assessment AS (
            SELECT ta.*,
                   (
                     SELECT aa.classroom_id
                     FROM assessment_assigns aa
                     WHERE aa.assessment_id = ta.assessment_id
                     LIMIT 1
                   ) AS classroom_id,
                   COALESCE((
                     SELECT COUNT(DISTINCT u.user_id)
                     FROM assessment_assigns aa
                     JOIN users u ON u.classroom_id = aa.classroom_id AND u.is_deleted = false
                     JOIN roles r ON r.role_id = u.role_id AND lower(r.role_name) = 'student'
                     WHERE aa.assessment_id = ta.assessment_id
                   ), 0) AS expected_count,
                   COALESCE((
                     SELECT COUNT(DISTINCT s.user_id)
                     FROM submissions s
                     JOIN users u ON u.user_id = s.user_id AND u.is_deleted = false
                     JOIN roles r ON r.role_id = u.role_id AND lower(r.role_name) = 'student'
                     JOIN assessment_assigns aa ON aa.assessment_id = ta.assessment_id
                                               AND aa.classroom_id = u.classroom_id
                     WHERE s.assessment_id = ta.assessment_id
                       AND s.is_deleted = false
                   ), 0) AS submitted_count
            FROM ay_assessments ta
        )
        SELECT pa.assessment_id,
               pa.title           AS task_name,
               pa.classroom_id,
               pa.start_at,
               pa.due_at,
               pa.status::text    AS status,
               CASE WHEN pa.expected_count = 0 THEN 0
                    ELSE LEAST(100, ROUND(pa.submitted_count * 100.0 / pa.expected_count)::int)
               END AS submission_rate
        FROM per_assessment pa
        ORDER BY pa.start_at DESC
        LIMIT #{limit}
    """)
    List<Map<String, Object>> findCurrentTasksByAcademicYear(@Param("teacherId") UUID teacherId,
                                                             @Param("limit") int limit);

    /**
     * Top N at-risk students in the academic year (avg score on AY assessments <= 49).
     * Pool: students enrolled in a classroom that received at least one AY assessment.
     * Keys per row:
     *   student_id, student_name, email, profile_image, classroom_id,
     *   average_score (int), completion_rate (int), late_rate (int), graded_task_count (int)
     */
    @Select("""
        WITH ay_assessments AS (
            SELECT a.assessment_id, a.due_at
            FROM assessments a
            WHERE a.user_id = #{teacherId}
              AND a.is_deleted = false
        ),
        assigned_student_tasks AS (
            SELECT DISTINCT
                u.user_id AS student_id,
                (u.first_name || ' ' || u.last_name) AS student_name,
                u.email,
                u.profile_image,
                u.classroom_id,
                ta.assessment_id,
                ta.due_at
            FROM ay_assessments ta
            JOIN assessment_assigns aa ON aa.assessment_id = ta.assessment_id
            JOIN users u ON u.classroom_id = aa.classroom_id AND u.is_deleted = false
            JOIN roles r ON r.role_id = u.role_id AND lower(r.role_name) = 'student'
        ),
        latest_subs AS (
            SELECT DISTINCT ON (ast.student_id, ast.assessment_id)
                   ast.student_id, ast.assessment_id, ast.due_at,
                   s.submission_id, s.status, s.submitted_at
            FROM assigned_student_tasks ast
            JOIN submissions s ON s.user_id = ast.student_id
                              AND s.assessment_id = ast.assessment_id
                              AND s.is_deleted = false
            ORDER BY ast.student_id, ast.assessment_id, s.submitted_at DESC, s.submission_id DESC
        ),
        student_stats AS (
            SELECT
                ast.student_id,
                ast.student_name,
                ast.email,
                ast.profile_image,
                ast.classroom_id,
                ROUND(AVG(g.score))::int AS average_score,
                COUNT(g.grade_id)::int   AS graded_task_count,
                COUNT(DISTINCT ast.assessment_id)::int AS assigned_count,
                COUNT(DISTINCT ls.assessment_id)::int AS submitted_count,
                COUNT(DISTINCT ls.assessment_id) FILTER (
                    WHERE ls.submitted_at > ls.due_at
                       OR ls.status = 'LATE'::submission_status_enum
                )::int AS late_count
            FROM assigned_student_tasks ast
            LEFT JOIN latest_subs ls ON ls.student_id = ast.student_id
                                    AND ls.assessment_id = ast.assessment_id
            LEFT JOIN grades g ON g.submission_id = ls.submission_id
            GROUP BY ast.student_id, ast.student_name, ast.email, ast.profile_image, ast.classroom_id
            HAVING AVG(g.score) <= 49
        )
        SELECT
            ss.student_id,
            ss.student_name,
            ss.email,
            ss.profile_image,
            ss.classroom_id,
            ss.average_score,
            ss.graded_task_count,
            CASE WHEN ss.assigned_count = 0 THEN 0
                 ELSE LEAST(100, ROUND(ss.submitted_count * 100.0 / ss.assigned_count)::int)
            END AS completion_rate,
            CASE WHEN ss.submitted_count = 0 THEN 0
                 ELSE LEAST(100, ROUND(ss.late_count * 100.0 / ss.submitted_count)::int)
            END AS late_rate
        FROM student_stats ss
        ORDER BY ss.average_score ASC
        LIMIT #{limit}
    """)
    List<Map<String, Object>> findAtRiskStudentsInAcademicYear(@Param("teacherId") UUID teacherId,
                                                               @Param("limit") int limit);

    /**
     * Latest IN_PROGRESS assessment in the AY with an open (non-CLOSED) meeting room.
     * Keys: assessment_id, task_name, meeting_room_id, student_count
     */
    @Select("""
        SELECT
            a.assessment_id,
            a.title AS task_name,
            mr.meeting_room_id,
            COALESCE((
                SELECT COUNT(DISTINCT u.user_id)
                FROM assessment_assigns aa
                JOIN users u ON u.classroom_id = aa.classroom_id AND u.is_deleted = false
                JOIN roles r ON r.role_id = u.role_id AND lower(r.role_name) = 'student'
                WHERE aa.assessment_id = a.assessment_id
            ), 0)::int AS student_count
        FROM assessments a
        JOIN meeting_rooms mr ON mr.assessment_id = a.assessment_id
        WHERE a.user_id = #{teacherId}
          AND a.is_deleted = false
          AND a.status = 'IN_PROGRESS'::assessment_status_enum
          AND mr.status != 'CLOSED'::meeting_status_enum
        ORDER BY a.created_at DESC
        LIMIT 1
    """)
    Map<String, Object> findReminderForAcademicYear(@Param("teacherId") UUID teacherId);

    // ============================================================
    // STUDENT DASHBOARD - scoped by AY; "personal" fields keyed by userId.
    // ============================================================

    /**
     * Student summary. Keys: total_tasks, total_submitted, total_late.
     * total_tasks = assessments in AY assigned to the student's classroom.
     */
    @Select("""
        WITH assigned AS (
            SELECT DISTINCT aa.assessment_id, a.due_at
            FROM assessment_assigns aa
            JOIN assessments a ON a.assessment_id = aa.assessment_id AND a.is_deleted = false
            JOIN users creator ON creator.user_id = a.user_id
            WHERE creator.academic_year_id = #{academicYearId}
              AND aa.classroom_id = (SELECT classroom_id FROM users WHERE user_id = #{userId})
        ),
        my_latest_subs AS (
            SELECT DISTINCT ON (s.assessment_id)
                   s.assessment_id, s.submission_id, s.status, s.submitted_at, a.due_at
            FROM submissions s
            JOIN assigned a ON a.assessment_id = s.assessment_id
            WHERE s.user_id = #{userId}
              AND s.is_deleted = false
            ORDER BY s.assessment_id, s.submitted_at DESC, s.submission_id DESC
        ),
        my_subs AS (
            SELECT s.submission_id, s.status, s.submitted_at, a.due_at
            FROM my_latest_subs s
            JOIN assigned a ON a.assessment_id = s.assessment_id
        )
        SELECT
            (SELECT COUNT(*) FROM assigned)::int AS total_tasks,
            (SELECT COUNT(*) FROM my_subs)::int AS total_submitted,
            (SELECT COUNT(*) FROM my_subs
              WHERE submitted_at > due_at OR status = 'LATE'::submission_status_enum)::int AS total_late
    """)
    Map<String, Object> findStudentSummary(@Param("userId") UUID userId,
                                           @Param("academicYearId") UUID academicYearId);

    /**
     * Student weekly trend rows for latest submissions on AY assessments. Keys per row:
     *   iso_dow, on_time, late_submission
     */
    @Select("""
        WITH assigned AS (
            SELECT DISTINCT a.assessment_id, a.due_at
            FROM assessment_assigns aa
            JOIN assessments a ON a.assessment_id = aa.assessment_id AND a.is_deleted = false
            JOIN users creator ON creator.user_id = a.user_id
            WHERE creator.academic_year_id = #{academicYearId}
              AND aa.classroom_id = (SELECT classroom_id FROM users WHERE user_id = #{userId})
        ),
        my_latest_subs AS (
            SELECT DISTINCT ON (s.assessment_id)
                   s.assessment_id, s.status, s.submitted_at, a.due_at
            FROM submissions s
            JOIN assigned a ON a.assessment_id = s.assessment_id
            WHERE s.user_id = #{userId}
              AND s.is_deleted = false
            ORDER BY s.assessment_id, s.submitted_at DESC, s.submission_id DESC
        )
        SELECT
            EXTRACT(ISODOW FROM submitted_at)::int AS iso_dow,
            COUNT(*) FILTER (
                WHERE submitted_at <= due_at
                  AND status != 'LATE'::submission_status_enum
            )::int AS on_time,
            COUNT(*) FILTER (
                WHERE submitted_at > due_at
                   OR status = 'LATE'::submission_status_enum
            )::int AS late_submission
        FROM my_latest_subs
        WHERE submitted_at >= #{weekStart}
          AND submitted_at <  #{weekEnd}
        GROUP BY EXTRACT(ISODOW FROM submitted_at)
    """)
    List<Map<String, Object>> findStudentWeeklyTrend(@Param("userId") UUID userId,
                                                     @Param("academicYearId") UUID academicYearId,
                                                     @Param("weekStart") Instant weekStart,
                                                     @Param("weekEnd") Instant weekEnd);

    /**
     * Student donut + average graded score on AY assessments. Keys:
     *   on_time_count, late_count, missed_count, avg_score
     */
    @Select("""
        WITH assigned AS (
            SELECT DISTINCT a.assessment_id, a.due_at
            FROM assessment_assigns aa
            JOIN assessments a ON a.assessment_id = aa.assessment_id AND a.is_deleted = false
            JOIN users creator ON creator.user_id = a.user_id
            WHERE creator.academic_year_id = #{academicYearId}
              AND aa.classroom_id = (SELECT classroom_id FROM users WHERE user_id = #{userId})
        ),
        my_subs AS (
            SELECT DISTINCT ON (s.assessment_id)
                   s.submission_id, s.status, s.submitted_at, a.due_at, s.assessment_id
            FROM submissions s
            JOIN assigned a ON a.assessment_id = s.assessment_id
            WHERE s.user_id = #{userId}
              AND s.is_deleted = false
            ORDER BY s.assessment_id, s.submitted_at DESC, s.submission_id DESC
        )
        SELECT
            (SELECT COUNT(*) FROM my_subs
               WHERE submitted_at <= due_at AND status != 'LATE'::submission_status_enum)::int AS on_time_count,
            (SELECT COUNT(*) FROM my_subs
               WHERE submitted_at >  due_at OR status = 'LATE'::submission_status_enum)::int AS late_count,
            (SELECT COUNT(*) FROM assigned
               WHERE due_at < now()
                 AND NOT EXISTS (SELECT 1 FROM my_subs ms WHERE ms.assessment_id = assigned.assessment_id))::int AS missed_count,
            (SELECT AVG(g.score)
               FROM my_subs s
               JOIN grades g ON g.submission_id = s.submission_id) AS avg_score
    """)
    Map<String, Object> findStudentDonut(@Param("userId") UUID userId,
                                         @Param("academicYearId") UUID academicYearId);

    /**
     * Per-classroom weekly progress, one row per classroom that has any AY assessment.
     * Keys per row:
     *   classroom_id,
     *   average_score (int)        - student's avg graded score this week in that classroom
     *   required_progress (int)    - % of this-week AY assessments in that classroom whose due_at <= now()
     *   submission_breakdown (int) - student's submitted / assigned this week in that classroom
     */
    @Select("""
        WITH student_classroom AS (
            SELECT classroom_id
            FROM users
            WHERE user_id = #{userId}
        ),
        week_assigned AS (
            SELECT DISTINCT aa.classroom_id, a.assessment_id, a.due_at
            FROM assessment_assigns aa
            JOIN assessments a ON a.assessment_id = aa.assessment_id AND a.is_deleted = false
            JOIN users creator ON creator.user_id = a.user_id
            WHERE creator.academic_year_id = #{academicYearId}
              AND aa.classroom_id = (SELECT classroom_id FROM student_classroom)
              AND a.start_at < #{weekEnd}
              AND a.due_at  >= #{weekStart}
        ),
        classroom_list AS (
            SELECT DISTINCT classroom_id FROM week_assigned
        ),
        my_subs AS (
            SELECT DISTINCT ON (wa.classroom_id, s.assessment_id)
                   s.submission_id, s.assessment_id, s.submitted_at, s.status,
                   wa.classroom_id, wa.due_at
            FROM submissions s
            JOIN week_assigned wa ON wa.assessment_id = s.assessment_id
            WHERE s.user_id = #{userId}
              AND s.is_deleted = false
            ORDER BY wa.classroom_id, s.assessment_id, s.submitted_at DESC, s.submission_id DESC
        )
        SELECT
            cl.classroom_id,
            COALESCE((
              SELECT ROUND(AVG(g.score))::int
              FROM my_subs ms
              JOIN grades g ON g.submission_id = ms.submission_id
              WHERE ms.classroom_id = cl.classroom_id
            ), 0) AS average_score,
            COALESCE((
              SELECT CASE WHEN COUNT(*) = 0 THEN 0
                          ELSE ROUND(COUNT(*) FILTER (WHERE due_at <= now()) * 100.0 / COUNT(*))::int
                     END
              FROM week_assigned wa
              WHERE wa.classroom_id = cl.classroom_id
            ), 0) AS required_progress,
            COALESCE((
              SELECT CASE WHEN total = 0 THEN 0 ELSE LEAST(100, ROUND(submitted * 100.0 / total)::int) END
              FROM (
                SELECT COUNT(*) AS total,
                       (SELECT COUNT(*) FROM my_subs ms WHERE ms.classroom_id = cl.classroom_id) AS submitted
                FROM week_assigned wa
                WHERE wa.classroom_id = cl.classroom_id
              ) t
            ), 0) AS submission_breakdown
        FROM classroom_list cl
    """)
    List<Map<String, Object>> findAcademicYearClassroomProgress(@Param("userId") UUID userId,
                                                                @Param("academicYearId") UUID academicYearId,
                                                                @Param("weekStart") Instant weekStart,
                                                                @Param("weekEnd") Instant weekEnd);

    /**
     * Full student dashboard summary. Scores are normalized against assessment.max_score.
     * Keys:
     *   total_tasks, active_now, submitted_count, on_time_count, late_count, missed_count,
     *   avg_score_percentage, total_hours_logged, this_month_hours
     */
    @Select("""
        WITH student_classroom AS (
            SELECT classroom_id
            FROM users
            WHERE user_id = #{userId}
        ),
        assigned AS (
            SELECT DISTINCT a.assessment_id, a.start_at, a.due_at, a.status, a.max_score
            FROM assessment_assigns aa
            JOIN assessments a ON a.assessment_id = aa.assessment_id AND a.is_deleted = false
            JOIN users creator ON creator.user_id = a.user_id
            WHERE creator.academic_year_id = #{academicYearId}
              AND aa.classroom_id = (SELECT classroom_id FROM student_classroom)
        ),
        my_latest_subs AS (
            SELECT DISTINCT ON (s.assessment_id)
                   s.assessment_id, s.submission_id, s.status, s.submitted_at,
                   a.due_at, a.max_score
            FROM submissions s
            JOIN assigned a ON a.assessment_id = s.assessment_id
            WHERE s.user_id = #{userId}
              AND s.is_deleted = false
            ORDER BY s.assessment_id, s.submitted_at DESC, s.submission_id DESC
        ),
        my_scores AS (
            SELECT ms.assessment_id, g.score, ms.max_score
            FROM my_latest_subs ms
            JOIN grades g ON g.submission_id = ms.submission_id
        ),
        my_work_sessions AS (
            SELECT ws.started_at, ws.ended_at
            FROM work_sessions ws
            JOIN assigned a ON a.assessment_id = ws.assessment_id
            WHERE ws.user_id = #{userId}
        )
        SELECT
            (SELECT COUNT(*) FROM assigned)::int AS total_tasks,
            (SELECT COUNT(*) FROM assigned
              WHERE status = 'IN_PROGRESS'::assessment_status_enum
                 OR (start_at <= now() AND due_at >= now()))::int AS active_now,
            (SELECT COUNT(*) FROM my_latest_subs)::int AS submitted_count,
            (SELECT COUNT(*) FROM my_latest_subs
              WHERE submitted_at <= due_at
                AND status != 'LATE'::submission_status_enum)::int AS on_time_count,
            (SELECT COUNT(*) FROM my_latest_subs
              WHERE submitted_at > due_at
                 OR status = 'LATE'::submission_status_enum)::int AS late_count,
            (SELECT COUNT(*) FROM assigned a
              WHERE a.due_at < now()
                AND NOT EXISTS (
                    SELECT 1 FROM my_latest_subs ms WHERE ms.assessment_id = a.assessment_id
                ))::int AS missed_count,
            (SELECT ROUND(AVG(score * 100.0 / NULLIF(max_score, 0)), 2)
             FROM my_scores
             WHERE max_score IS NOT NULL AND max_score > 0) AS avg_score_percentage,
            COALESCE((
                SELECT ROUND(SUM(GREATEST(EXTRACT(EPOCH FROM (COALESCE(ended_at, now()) - started_at)), 0)) / 3600.0, 2)
                FROM my_work_sessions
            ), 0) AS total_hours_logged,
            COALESCE((
                SELECT ROUND(SUM(GREATEST(EXTRACT(EPOCH FROM (COALESCE(ended_at, now()) - started_at)), 0)) / 3600.0, 2)
                FROM my_work_sessions
                WHERE started_at >= #{monthStart}
                  AND started_at <  #{monthEnd}
            ), 0) AS this_month_hours
    """)
    Map<String, Object> findStudentDashboardSummary(@Param("userId") UUID userId,
                                                    @Param("academicYearId") UUID academicYearId,
                                                    @Param("monthStart") Instant monthStart,
                                                    @Param("monthEnd") Instant monthEnd);

    /**
     * Score trend over assigned tasks. your_score and class_average_score are percentages.
     */
    @Select("""
        WITH student_classroom AS (
            SELECT classroom_id
            FROM users
            WHERE user_id = #{userId}
        ),
        assigned AS (
            SELECT DISTINCT a.assessment_id, a.title, a.max_score, a.start_at, a.created_at
            FROM assessment_assigns aa
            JOIN assessments a ON a.assessment_id = aa.assessment_id AND a.is_deleted = false
            JOIN users creator ON creator.user_id = a.user_id
            WHERE creator.academic_year_id = #{academicYearId}
              AND aa.classroom_id = (SELECT classroom_id FROM student_classroom)
        ),
        my_latest_subs AS (
            SELECT DISTINCT ON (s.assessment_id)
                   s.assessment_id, s.submission_id
            FROM submissions s
            JOIN assigned a ON a.assessment_id = s.assessment_id
            WHERE s.user_id = #{userId}
              AND s.is_deleted = false
            ORDER BY s.assessment_id, s.submitted_at DESC, s.submission_id DESC
        ),
        my_scores AS (
            SELECT ms.assessment_id, g.score
            FROM my_latest_subs ms
            LEFT JOIN grades g ON g.submission_id = ms.submission_id
        ),
        class_latest_subs AS (
            SELECT DISTINCT ON (s.user_id, s.assessment_id)
                   s.user_id, s.assessment_id, s.submission_id
            FROM submissions s
            JOIN assigned a ON a.assessment_id = s.assessment_id
            JOIN users u ON u.user_id = s.user_id
                        AND u.classroom_id = (SELECT classroom_id FROM student_classroom)
                        AND u.is_deleted = false
            JOIN roles r ON r.role_id = u.role_id AND lower(r.role_name) = 'student'
            WHERE s.is_deleted = false
            ORDER BY s.user_id, s.assessment_id, s.submitted_at DESC, s.submission_id DESC
        ),
        class_scores AS (
            SELECT cls.assessment_id,
                   AVG(g.score * 100.0 / NULLIF(a.max_score, 0)) AS class_average_score
            FROM class_latest_subs cls
            JOIN assigned a ON a.assessment_id = cls.assessment_id
            JOIN grades g ON g.submission_id = cls.submission_id
            WHERE a.max_score IS NOT NULL AND a.max_score > 0
            GROUP BY cls.assessment_id
        )
        SELECT
            a.assessment_id AS task_id,
            a.title AS task_label,
            CASE WHEN ms.score IS NULL OR a.max_score IS NULL OR a.max_score = 0 THEN NULL
                 ELSE ROUND(ms.score * 100.0 / a.max_score)::int
            END AS your_score,
            CASE WHEN cs.class_average_score IS NULL THEN NULL
                 ELSE ROUND(cs.class_average_score)::int
            END AS class_average_score
        FROM assigned a
        LEFT JOIN my_scores ms ON ms.assessment_id = a.assessment_id
        LEFT JOIN class_scores cs ON cs.assessment_id = a.assessment_id
        ORDER BY a.start_at ASC, a.created_at ASC, a.title ASC
    """)
    List<Map<String, Object>> findStudentScoreTrendOverTasks(@Param("userId") UUID userId,
                                                             @Param("academicYearId") UUID academicYearId);

    /**
     * Weekly logged hours vs required hours. Required hours use all calendar days
     * in each task/week overlap because no working-day schedule is stored.
     */
    @Select("""
        WITH student_classroom AS (
            SELECT classroom_id
            FROM users
            WHERE user_id = #{userId}
        ),
        assigned AS (
            SELECT DISTINCT a.assessment_id, a.start_at, a.due_at, COALESCE(a.required_daily_minutes, 0) AS required_daily_minutes
            FROM assessment_assigns aa
            JOIN assessments a ON a.assessment_id = aa.assessment_id AND a.is_deleted = false
            JOIN users creator ON creator.user_id = a.user_id
            WHERE creator.academic_year_id = #{academicYearId}
              AND aa.classroom_id = (SELECT classroom_id FROM student_classroom)
        ),
        bounds AS (
            SELECT date_trunc('week', MIN(start_at)) AS start_week,
                   date_trunc('week', MAX(due_at)) AS end_week
            FROM assigned
        ),
        weeks AS (
            SELECT gs.week_start
            FROM bounds b
            CROSS JOIN LATERAL generate_series(b.start_week, b.end_week, interval '1 week') AS gs(week_start)
            WHERE b.start_week IS NOT NULL
              AND b.end_week IS NOT NULL
        ),
        required_by_week AS (
            SELECT
                w.week_start,
                ROUND(
                    COALESCE(SUM(
                        GREATEST(
                            0,
                            LEAST(a.due_at::date, (w.week_start + interval '6 days')::date)
                            - GREATEST(a.start_at::date, w.week_start::date)
                            + 1
                        ) * a.required_daily_minutes
                    ), 0) / 60.0,
                    2
                ) AS required_hours
            FROM weeks w
            JOIN assigned a ON a.start_at::date <= (w.week_start + interval '6 days')::date
                           AND a.due_at::date >= w.week_start::date
            GROUP BY w.week_start
        ),
        logged_by_week AS (
            SELECT
                date_trunc('week', ws.started_at) AS week_start,
                ROUND(SUM(GREATEST(EXTRACT(EPOCH FROM (COALESCE(ws.ended_at, now()) - ws.started_at)), 0)) / 3600.0, 2) AS logged_hours
            FROM work_sessions ws
            JOIN assigned a ON a.assessment_id = ws.assessment_id
            WHERE ws.user_id = #{userId}
            GROUP BY date_trunc('week', ws.started_at)
        )
        SELECT
            ROW_NUMBER() OVER (ORDER BY w.week_start)::int AS week_number,
            COALESCE(l.logged_hours, 0) AS logged_hours,
            COALESCE(r.required_hours, 0) AS required_hours
        FROM weeks w
        LEFT JOIN logged_by_week l ON l.week_start = w.week_start
        LEFT JOIN required_by_week r ON r.week_start = w.week_start
        ORDER BY w.week_start ASC
    """)
    List<Map<String, Object>> findStudentWeeklyLoggedVsRequiredHours(@Param("userId") UUID userId,
                                                                     @Param("academicYearId") UUID academicYearId);
}
