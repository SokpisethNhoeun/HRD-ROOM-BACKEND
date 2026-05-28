package org.hrdroom.hrdroombackend.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hrdroom.hrdroombackend.client.GeminiClient;
import org.hrdroom.hrdroombackend.model.response.TeacherAiQueryResponse;
import org.hrdroom.hrdroombackend.model.response.TeacherAiStreamEvent;
import org.hrdroom.hrdroombackend.service.QuestionRouter;
import org.hrdroom.hrdroombackend.service.TeacherAiService;
import org.hrdroom.hrdroombackend.utils.SqlSafetyValidator;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.concurrent.DelegatingSecurityContextCallable;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnExpression("'${gemini.api-key:}' != ''")
public class TeacherAiServiceImpl implements TeacherAiService {

    private static final String SCHEMA_PROMPT = """
            You are a PostgreSQL expert helping a teacher analyze student data across ALL
            classrooms in the HRDRoom platform. Generate ONE read-only SELECT query.

            OUTPUT RULES
            - Output ONLY raw SQL. No markdown fences, no comments, no explanation.
            - SELECT or WITH only. Never INSERT/UPDATE/DELETE/DROP/TRUNCATE/ALTER/CREATE.
            - A single statement. No semicolons except a trailing one.
            - Add LIMIT 200 unless the user asked for a COUNT/aggregate.
            - Filter `is_deleted = false` on tables that have it.

            TABLES (column lists are partial)
            users(user_id, first_name, last_name, email, classroom_id, academic_year_id, role_id, is_deleted, last_login_at)
            roles(role_id, role_name)
            subjects(subject_id, subject_name, is_deleted)
            assessments(assessment_id, title, max_score, start_at, due_at, allow_late_submissions, user_id, subject_id, is_deleted)
            assessment_assigns(assessment_assign_id, assigned_at, classroom_id, assessment_id)
            submissions(submission_id, submitted_at, is_resubmission, user_id, assessment_id, is_deleted)
            submission_resources(submission_resource_id, file_name, submission_id, uploaded_at)
            grades(grade_id, score, feedback, graded_at, submission_id, user_id)
            work_sessions(work_session_id, started_at, ended_at, user_id, assessment_id)
            meeting_rooms(meeting_room_id, title, closed_at, assessment_id)
            meeting_participant_sessions(joined_at, left_at, meeting_room_id, user_id)
            calendar_events(start_at, end_at, user_id, assessment_id, category_id)
            reports(title, start_date, end_date, user_id, assessment_id, classroom_id, subject_id, is_deleted)
            user_activity_logs(user_activity_log_id, created_at, user_id)

            RELATIONSHIPS
            - users.role_id -> roles.role_id. Students = roles.role_name = 'student'.
            - users.classroom_id is an opaque UUID; classrooms live in an external service.
            - assessments.user_id -> users.user_id (the teacher who authored the assessment).
            - assessments.subject_id -> subjects.subject_id.
            - assessment_assigns links an assessment to the classrooms that received it
              (assessment_id, classroom_id). Join with users.classroom_id to enumerate
              the students who were assigned a given assessment.
            - submissions.user_id -> users.user_id (the student who submitted).
            - submissions.assessment_id -> assessments.assessment_id.
            - grades.submission_id -> submissions.submission_id. grades.user_id is the
              student graded (denormalized).
            - Late submission: submissions.submitted_at > assessments.due_at.
            - Missing submission: an (assessment, student-in-an-assigned-classroom) pair
              with no row in submissions.
            - Study time: work_sessions duration = ended_at - started_at. Exclude rows
              where ended_at IS NULL. Join users and roles, and only count rows where
              roles.role_name = 'student'. Never count teacher work_sessions.
            - Activity logs: user_activity_logs are student activity only. Join users
              and roles, and only count rows where roles.role_name = 'student'. Never
              count teacher user_activity_logs.
            - Attendance: meeting_participant_sessions for the meeting_room of an assessment.

            DEFINITIONS
            - "At-risk student" = average grade <= 49 OR >= 3 missing submissions in the window.
            - "Recent" without a number = last 30 days.

            Question: {question}
            SQL:
            """;

    private static final List<String> SUGGESTED_QUESTIONS = List.of(
            "How many students have a high average score (GPA)?",
            "How many students regularly submit assignments on time or late?",
            "How many students are at risk of dropping out?"
    );

    private final QuestionRouter questionRouter;
    private final GeminiClient geminiClient;
    private final SqlSafetyValidator sqlSafetyValidator;
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @Override
    public List<String> suggestedQuestions() {
        return SUGGESTED_QUESTIONS;
    }

    @Override
    public TeacherAiQueryResponse ask(String question) {
        Optional<TeacherAiQueryResponse> routed = questionRouter.tryRoute(question);
        if (routed.isPresent()) {
            TeacherAiQueryResponse r = routed.get();
            return new TeacherAiQueryResponse(question, r.source(), null, null, null, r.answer());
        }

        log.info("No router intent matched, falling back to text-to-SQL");

        String rawSql = geminiClient.generateSql(question, SCHEMA_PROMPT);
        String safeSql = sqlSafetyValidator.assertReadOnlySelectAndEnforceLimit(rawSql);

        List<Map<String, Object>> rows = namedParameterJdbcTemplate.queryForList(safeSql, new MapSqlParameterSource());
        String answer = geminiClient.summarize(question, rows);

        return new TeacherAiQueryResponse(
                question,
                "ai:text-to-sql",
                safeSql,
                rows.size(),
                rows,
                answer
        );
    }

    @Override
    public Flux<TeacherAiStreamEvent> askStreaming(String question) {
        SecurityContext ctx = SecurityContextHolder.getContext();
        return Mono.fromCallable(
                        DelegatingSecurityContextCallable.create(
                                () -> questionRouter.tryRoute(question), ctx))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(routed -> {
                    if (routed.isPresent()) {
                        TeacherAiQueryResponse r = routed.get();
                        return Flux.just(
                                TeacherAiStreamEvent.stage("router_check"),
                                TeacherAiStreamEvent.answerToken(r.answer()),
                                TeacherAiStreamEvent.done()
                        );
                    }
                    return Flux.<TeacherAiStreamEvent>just(
                                    TeacherAiStreamEvent.stage("router_check"))
                            .concatWith(runLlmFallbackStreaming(question));
                })
                .onErrorResume(ex -> {
                    log.error("askStreaming failed", ex);
                    return Flux.just(
                            TeacherAiStreamEvent.error(ex.getMessage()),
                            TeacherAiStreamEvent.done()
                    );
                });
    }

    private Flux<TeacherAiStreamEvent> runLlmFallbackStreaming(String question) {
        Mono<String> sqlMono = Mono.fromCallable(() ->
                        sqlSafetyValidator.assertReadOnlySelectAndEnforceLimit(
                                geminiClient.generateSql(question, SCHEMA_PROMPT)))
                .subscribeOn(Schedulers.boundedElastic());

        return Flux.just(TeacherAiStreamEvent.stage("generating_sql"))
                .concatWith(sqlMono.flatMapMany(safeSql ->
                        Flux.just(
                                TeacherAiStreamEvent.sql(safeSql),
                                TeacherAiStreamEvent.stage("executing")
                        ).concatWith(
                                Mono.fromCallable(() -> namedParameterJdbcTemplate.queryForList(
                                                safeSql, new MapSqlParameterSource()))
                                        .subscribeOn(Schedulers.boundedElastic())
                                        .flatMapMany(rows -> Flux.<TeacherAiStreamEvent>just(
                                                        TeacherAiStreamEvent.rows(rows.size(), rows),
                                                        TeacherAiStreamEvent.stage("summarizing"))
                                                .concatWith(geminiClient
                                                        .streamSummarize(question, rows)
                                                        .map(TeacherAiStreamEvent::answerToken)))
                        )
                ))
                .concatWith(Flux.just(TeacherAiStreamEvent.done()));
    }
}
