package org.hrdroom.hrdroombackend.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.model.entity.Classroom;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.hrdroom.hrdroombackend.model.enumeration.AssessmentStatus;
import org.hrdroom.hrdroombackend.model.response.ActivityLogResponse;
import org.hrdroom.hrdroombackend.model.response.CurrentTaskResponse;
import org.hrdroom.hrdroombackend.model.response.DonutSegmentResponse;
import org.hrdroom.hrdroombackend.model.response.LegendItemResponse;
import org.hrdroom.hrdroombackend.model.response.RecentTaskResponse;
import org.hrdroom.hrdroombackend.model.response.ReminderResponse;
import org.hrdroom.hrdroombackend.model.response.StudentDashboardResponse;
import org.hrdroom.hrdroombackend.model.response.StudentInfoResponse;
import org.hrdroom.hrdroombackend.model.response.StudentProgressResponse;
import org.hrdroom.hrdroombackend.model.response.StudentSummaryResponse;
import org.hrdroom.hrdroombackend.model.response.SubmissionDonutResponse;
import org.hrdroom.hrdroombackend.model.response.SubmissionTrendPointResponse;
import org.hrdroom.hrdroombackend.model.response.SubmissionTrendResponse;
import org.hrdroom.hrdroombackend.model.response.TeacherDashboardResponse;
import org.hrdroom.hrdroombackend.model.response.TeacherDashboardSummaryResponse;
import org.hrdroom.hrdroombackend.model.response.TeacherSuggestionStatsResponse;
import org.hrdroom.hrdroombackend.model.response.TeacherSummaryResponse;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.model.response.WeeklyVsRequiredPointResponse;
import org.hrdroom.hrdroombackend.model.response.WeeklyVsRequiredResponse;
import org.hrdroom.hrdroombackend.repository.DashboardRepository;
import org.hrdroom.hrdroombackend.repository.UserRepository;
import org.hrdroom.hrdroombackend.service.ActivityLogService;
import org.hrdroom.hrdroombackend.service.ClassroomService;
import org.hrdroom.hrdroombackend.service.DashboardService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardServiceImpl implements DashboardService {

    private static final int AT_RISK_THRESHOLD = 49;
    private static final int RECENT_TASKS_LIMIT = 4;
    private static final int CURRENT_TASKS_LIMIT = 2;
    private static final int AT_RISK_STUDENTS_LIMIT = 3;
    private static final int ACTIVITY_LOGS_LIMIT = 5;

    private static final List<String> WEEKDAY_LABELS = List.of("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun");

    private final DashboardRepository dashboardRepository;
    private final ActivityLogService activityLogService;
    private final UserRepository userRepository;
    private final ClassroomService classroomService;
    private final UserAuthenticated userAuthenticated;

    @Override
    @Cacheable(value = "dashboard", key = "@userAuthenticated.currentUser.userId", unless = "#result == null")
    public Object getDashboard() {
        String role = userAuthenticated.getCurrentUser().getRole();
        if ("teacher".equalsIgnoreCase(role)) {
            return getTeacherDashboard();
        } else if ("student".equalsIgnoreCase(role)) {
            return getStudentDashboard();
        }
        throw new ResourceNotFoundException("Role not supported for dashboard");
    }

    @Override
    @Cacheable(value = "dashboardSummary", key = "@userAuthenticated.currentUser.userId", unless = "#result == null")
    public Object getSummary() {
        String role = userAuthenticated.getCurrentUser().getRole();
        if ("teacher".equalsIgnoreCase(role)) {
            return getTeacherSummary();
        } else if ("student".equalsIgnoreCase(role)) {
            return getStudentSummary();
        }
        throw new ResourceNotFoundException("Role not supported for summary");
    }

    @Override
    @Cacheable(value = "submissionTrend", key = "@userAuthenticated.currentUser.userId", unless = "#result == null")
    public SubmissionTrendResponse getSubmissionTrend() {
        String role = userAuthenticated.getCurrentUser().getRole();
        if ("teacher".equalsIgnoreCase(role)) {
            return getTeacherSubmissionTrend();
        } else if ("student".equalsIgnoreCase(role)) {
            return getStudentSubmissionTrend();
        }
        throw new ResourceNotFoundException("Role not supported for submission trend");
    }

    // ============================================================
    // TEACHER
    // ============================================================

    @Override
    public TeacherDashboardResponse getTeacherDashboard() {
        return new TeacherDashboardResponse(
                buildTeacherDashboardSummary(loadTeacherContext()),
                getTeacherSubmissionTrend(),
                getTeacherRecentTasks(),
                getTeacherStudentProgress(),
                getTeacherCurrentTasks(),
                getTeacherReminder()
        );
    }

    @Override
    public TeacherSummaryResponse getTeacherSummary() {
        TeacherContext ctx = loadTeacherContext();
        return buildTeacherSummary(ctx.teacherId());
    }

    @Override
    public SubmissionTrendResponse getTeacherSubmissionTrend() {
        TeacherContext ctx = loadTeacherContext();
        return buildSubmissionTrend(dashboardRepository.findTeacherWeeklyTrend(
                ctx.teacherId(), ctx.week().start(), ctx.week().end()));
    }

    @Override
    @Cacheable(value = "recentTasks", key = "@userAuthenticated.currentUser.userId", unless = "#result == null")
    public List<RecentTaskResponse> getTeacherRecentTasks() {
        TeacherContext ctx = loadTeacherContext();
        return buildRecentTasks(dashboardRepository.findRecentTasksByAcademicYear(
                ctx.teacherId(), RECENT_TASKS_LIMIT));
    }

    @Override
    @Cacheable(value = "studentProgress", key = "@userAuthenticated.currentUser.userId", unless = "#result == null")
    public List<StudentProgressResponse> getTeacherStudentProgress() {
        TeacherContext ctx = loadTeacherContext();
        return buildStudentProgress(dashboardRepository.findAtRiskStudentsInAcademicYear(
                ctx.teacherId(), AT_RISK_STUDENTS_LIMIT));
    }

    @Override
    @Cacheable(value = "currentTasks", key = "@userAuthenticated.currentUser.userId", unless = "#result == null")
    public List<CurrentTaskResponse> getTeacherCurrentTasks() {
        TeacherContext ctx = loadTeacherContext();
        return buildCurrentTasks(dashboardRepository.findCurrentTasksByAcademicYear(
                ctx.teacherId(), CURRENT_TASKS_LIMIT));
    }

    @Override
    @Cacheable(value = "teacherReminder", key = "@userAuthenticated.currentUser.userId", unless = "#result == null")
    public ReminderResponse getTeacherReminder() {
        TeacherContext ctx = loadTeacherContext();
        return buildReminder(dashboardRepository.findReminderForAcademicYear(ctx.teacherId()));
    }

    @Override
    public TeacherSuggestionStatsResponse getTeacherSuggestionStats() {
        TeacherContext ctx = loadTeacherContext();
        Map<String, Object> row = dashboardRepository.findTeacherSuggestionStats(ctx.teacherId());
        return new TeacherSuggestionStatsResponse(
                asInt(row, "high_gpa_students"),
                asInt(row, "on_time_students"),
                asInt(row, "late_students"),
                asInt(row, "at_risk_students")
        );
    }

    private TeacherContext loadTeacherContext() {
        UserResponse me = userAuthenticated.getCurrentUser();
        User user = userRepository.findUserById(me.getUserId());
        if (user == null) {
            throw new ResourceNotFoundException("Teacher not found");
        }
        WeekRange week = currentIsoWeek(user.getTimeZone());
        return new TeacherContext(me.getUserId(), week);
    }

    private TeacherSummaryResponse buildTeacherSummary(UUID teacherId) {
        Map<String, Object> row = dashboardRepository.findTeacherSummary(teacherId);
        int totalTasks = asInt(row, "total_tasks");
        int expected   = asInt(row, "expected_count");
        int submitted  = asInt(row, "submitted_count");
        int late       = asInt(row, "late_count");
        int atRisk     = asInt(row, "at_risk_count");

        int totalSubmissionRate = percentageInt(submitted, expected);
        int lateSubmissionRate  = percentageInt(late, submitted);

        return new TeacherSummaryResponse(totalTasks, totalSubmissionRate, lateSubmissionRate, atRisk);
    }

    private TeacherDashboardSummaryResponse buildTeacherDashboardSummary(TeacherContext ctx) {
        Map<String, Object> metrics = dashboardRepository.findTeacherDashboardSummaryMetrics(ctx.teacherId());
        WeekRange previousWeek = new WeekRange(
                ctx.week().start().minus(7, ChronoUnit.DAYS),
                ctx.week().start()
        );
        Map<String, Object> weeklyRates = dashboardRepository.findTeacherDashboardWeeklyRates(
                ctx.teacherId(),
                ctx.week().start(),
                ctx.week().end(),
                previousWeek.start(),
                previousWeek.end()
        );

        double currentSubmissionRate = rate(
                asInt(weeklyRates, "current_submitted_count"),
                asInt(weeklyRates, "current_expected_count")
        );
        double previousSubmissionRate = rate(
                asInt(weeklyRates, "previous_submitted_count"),
                asInt(weeklyRates, "previous_expected_count")
        );
        double currentLateRate = rate(
                asInt(weeklyRates, "current_late_count"),
                asInt(weeklyRates, "current_submitted_count")
        );
        double previousLateRate = rate(
                asInt(weeklyRates, "previous_late_count"),
                asInt(weeklyRates, "previous_submitted_count")
        );

        return new TeacherDashboardSummaryResponse(
                new TeacherDashboardSummaryResponse.TotalTasks(
                        asInt(metrics, "total_tasks"),
                        asInt(metrics, "total_classes")
                ),
                new TeacherDashboardSummaryResponse.ValueMetric(asInt(metrics, "active_tasks")),
                buildRateMetric(currentSubmissionRate, previousSubmissionRate),
                buildRateMetric(currentLateRate, previousLateRate),
                new TeacherDashboardSummaryResponse.ValueMetric(asInt(metrics, "at_risk_count"))
        );
    }

    private TeacherDashboardSummaryResponse.RateMetric buildRateMetric(double current, double previous) {
        double delta = roundToTwo(current - previous);
        return new TeacherDashboardSummaryResponse.RateMetric(
                current,
                roundToTwo(Math.abs(delta)),
                changeDirection(delta),
                "vs last week"
        );
    }

    private List<RecentTaskResponse> buildRecentTasks(List<Map<String, Object>> rows) {
        List<RecentTaskResponse> out = new ArrayList<>(rows.size());
        for (Map<String, Object> r : rows) {
            UUID classroomId = asUuid(r, "classroom_id");
            ClassroomMeta meta = resolveClassroom(classroomId);
            out.add(new RecentTaskResponse(
                    asUuid(r, "assessment_id"),
                    asString(r, "task_name"),
                    classroomId,
                    meta.name(),
                    meta.abbre(),
                    asInstant(r, "due_at"),
                    asInt(r, "submission_rate"),
                    parseAssessmentStatus(asString(r, "status"))
            ));
        }
        return out;
    }

    private List<CurrentTaskResponse> buildCurrentTasks(List<Map<String, Object>> rows) {
        List<CurrentTaskResponse> out = new ArrayList<>(rows.size());
        for (Map<String, Object> r : rows) {
            UUID classroomId = asUuid(r, "classroom_id");
            ClassroomMeta meta = resolveClassroom(classroomId);
            out.add(new CurrentTaskResponse(
                    asUuid(r, "assessment_id"),
                    asString(r, "task_name"),
                    classroomId,
                    meta.name(),
                    meta.abbre(),
                    asInstant(r, "start_at"),
                    asInstant(r, "due_at"),
                    asInt(r, "submission_rate"),
                    parseAssessmentStatus(asString(r, "status"))
            ));
        }
        return out;
    }

    private List<StudentProgressResponse> buildStudentProgress(List<Map<String, Object>> rows) {
        List<StudentProgressResponse> out = new ArrayList<>(rows.size());
        for (Map<String, Object> r : rows) {
            int avg = asInt(r, "average_score");
            UUID classroomId = asUuid(r, "classroom_id");
            ClassroomMeta meta = resolveClassroom(classroomId);
            String status = avg <= AT_RISK_THRESHOLD ? "AT_RISK" : "ON_TRACK";
            out.add(new StudentProgressResponse(
                    asUuid(r, "student_id"),
                    asString(r, "student_name"),
                    asString(r, "email"),
                    asString(r, "profile_image"),
                    classroomId,
                    meta.name(),
                    meta.abbre(),
                    avg,
                    asInt(r, "completion_rate"),
                    asInt(r, "late_rate"),
                    asInt(r, "graded_task_count"),
                    status
            ));
        }
        return out;
    }

    private ReminderResponse buildReminder(Map<String, Object> row) {
        if (row == null || row.isEmpty()) {
            return null;
        }
        String taskName = asString(row, "task_name");
        int students = asInt(row, "student_count");
        return new ReminderResponse(
                taskName + " Right Now?",
                "This meeting has " + students + " students.",
                "Start Meeting",
                asUuid(row, "assessment_id"),
                asUuid(row, "meeting_room_id")
        );
    }

    // ============================================================
    // STUDENT
    // ============================================================

    @Override
    public StudentDashboardResponse getStudentDashboard() {
        StudentContext ctx = loadStudentContext();
        Map<String, Object> summary = dashboardRepository.findStudentDashboardSummary(
                ctx.userId(), ctx.academicYearId(), ctx.month().start(), ctx.month().end());
        return new StudentDashboardResponse(
                buildStudentDashboardInfo(ctx.user()),
                buildStudentDashboardSummary(summary),
                buildScoreTrendOverTasks(dashboardRepository.findStudentScoreTrendOverTasks(
                        ctx.userId(), ctx.academicYearId())),
                buildStudentDashboardDonut(summary),
                buildWeeklyLoggedVsRequiredHours(dashboardRepository.findStudentWeeklyLoggedVsRequiredHours(
                        ctx.userId(), ctx.academicYearId())),
                activityLogService.getActivityLogs(ctx.userId(), ACTIVITY_LOGS_LIMIT)
        );
    }

    @Override
    @Cacheable(value = "studentInfo", key = "@userAuthenticated.currentUser.userId", unless = "#result == null")
    public StudentInfoResponse getStudentInfo() {
        StudentContext ctx = loadStudentContext();
        return buildStudentInfo(ctx.user());
    }

    @Override
    public StudentSummaryResponse getStudentSummary() {
        StudentContext ctx = loadStudentContext();
        return buildStudentSummary(ctx.userId(), ctx.academicYearId());
    }

    @Override
    @Cacheable(value = "submissionDonut", key = "@userAuthenticated.currentUser.userId", unless = "#result == null")
    public SubmissionDonutResponse getStudentSubmissionTrendsDonut() {
        StudentContext ctx = loadStudentContext();
        return buildStudentDonut(ctx.userId(), ctx.academicYearId());
    }

    @Override
    public SubmissionTrendResponse getStudentSubmissionTrend() {
        StudentContext ctx = loadStudentContext();
        return buildSubmissionTrend(dashboardRepository.findStudentWeeklyTrend(
                ctx.userId(), ctx.academicYearId(), ctx.week().start(), ctx.week().end()));
    }

    @Override
    @Cacheable(value = "weeklyProgress", key = "@userAuthenticated.currentUser.userId", unless = "#result == null")
    public WeeklyVsRequiredResponse getStudentWeeklyVsRequiredProgress() {
        StudentContext ctx = loadStudentContext();
        StudentInfoResponse info = buildStudentInfo(ctx.user());
        return buildWeeklyVsRequired(ctx.userId(), ctx.academicYearId(), ctx.week(), info);
    }

    @Override
    public List<ActivityLogResponse> getStudentActivityLogs() {
        StudentContext ctx = loadStudentContext();
        return activityLogService.getActivityLogs(ctx.userId(), ACTIVITY_LOGS_LIMIT);
    }

    private StudentContext loadStudentContext() {
        UserResponse me = userAuthenticated.getCurrentUser();
        UUID userId = me.getUserId();
        User user = userRepository.findUserById(userId);
        if (user == null) {
            throw new ResourceNotFoundException("Student not found");
        }
        UUID academicYearId = resolveAcademicYearId(me, user);
        WeekRange week = currentIsoWeek(user.getTimeZone());
        MonthRange month = currentMonth(user.getTimeZone());
        return new StudentContext(userId, academicYearId, week, month, user);
    }

    private StudentDashboardResponse.Student buildStudentDashboardInfo(User user) {
        ClassroomMeta meta = resolveClassroom(user.getClassroomId());
        return new StudentDashboardResponse.Student(
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                user.getProfileImage(),
                user.getClassroomId(),
                meta.name(),
                meta.abbre()
        );
    }

    private StudentDashboardResponse.Summary buildStudentDashboardSummary(Map<String, Object> row) {
        int totalTasks = asInt(row, "total_tasks");
        int activeNow = asInt(row, "active_now");
        int submitted = asInt(row, "submitted_count");
        int onTime = asInt(row, "on_time_count");
        int completionRate = percentageInt(submitted, totalTasks);

        return new StudentDashboardResponse.Summary(
                new StudentDashboardResponse.TaskAssigned(totalTasks, activeNow),
                new StudentDashboardResponse.TaskCompleted(submitted, completionRate),
                new StudentDashboardResponse.TotalHoursLogged(
                        asDouble(row, "total_hours_logged"),
                        asDouble(row, "this_month_hours")
                ),
                new StudentDashboardResponse.OnTimeRate(onTime, onTime, submitted)
        );
    }

    private StudentDashboardResponse.ScoreTrendOverTasks buildScoreTrendOverTasks(List<Map<String, Object>> rows) {
        List<StudentDashboardResponse.ScoreTrendPoint> data = new ArrayList<>(rows.size());
        for (Map<String, Object> row : rows) {
            data.add(new StudentDashboardResponse.ScoreTrendPoint(
                    asUuid(row, "task_id"),
                    asString(row, "task_label"),
                    asIntegerOrNull(row, "your_score"),
                    asIntegerOrNull(row, "class_average_score"),
                    null
            ));
        }
        return new StudentDashboardResponse.ScoreTrendOverTasks(
                "Score Trend over Tasks",
                "Shows how the student's scores have changed task by task",
                "Task",
                "Score (%)",
                List.of(
                        new LegendItemResponse("yourScore", "Your Score"),
                        new LegendItemResponse("classAverageScore", "Class Average")
                ),
                data
        );
    }

    private StudentDashboardResponse.SubmissionTrendsDonut buildStudentDashboardDonut(Map<String, Object> row) {
        int onTime = asInt(row, "on_time_count");
        int late = asInt(row, "late_count");
        int missed = asInt(row, "missed_count");
        int total = onTime + late + missed;

        List<StudentDashboardResponse.SubmissionTrendSegment> data = List.of(
                new StudentDashboardResponse.SubmissionTrendSegment("MISSED", "Missed", missed, percentage(missed, total)),
                new StudentDashboardResponse.SubmissionTrendSegment("ON_TIME", "On Time", onTime, percentage(onTime, total)),
                new StudentDashboardResponse.SubmissionTrendSegment("LATE", "Late", late, percentage(late, total))
        );
        return new StudentDashboardResponse.SubmissionTrendsDonut(
                "Submission Trends",
                asDoubleOrNull(row, "avg_score_percentage"),
                "Overall",
                data
        );
    }

    private StudentDashboardResponse.WeeklyVsRequiredProgress buildWeeklyLoggedVsRequiredHours(List<Map<String, Object>> rows) {
        List<StudentDashboardResponse.WeeklyVsRequiredPoint> data = new ArrayList<>(rows.size());
        for (Map<String, Object> row : rows) {
            data.add(new StudentDashboardResponse.WeeklyVsRequiredPoint(
                    "Week " + asInt(row, "week_number"),
                    asDouble(row, "logged_hours"),
                    asDouble(row, "required_hours")
            ));
        }
        return new StudentDashboardResponse.WeeklyVsRequiredProgress(
                "Weekly vs Required Progress",
                "Week",
                "Hours",
                List.of(
                        new LegendItemResponse("loggedHours", "Logged"),
                        new LegendItemResponse("requiredHours", "Required")
                ),
                data
        );
    }

    private StudentInfoResponse buildStudentInfo(User user) {
        ClassroomMeta meta = resolveClassroom(user.getClassroomId());
        return new StudentInfoResponse(
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                user.getProfileImage(),
                user.getClassroomId(),
                meta.name(),
                meta.abbre()
        );
    }

    private StudentSummaryResponse buildStudentSummary(UUID userId, UUID academicYearId) {
        Map<String, Object> row = dashboardRepository.findStudentSummary(userId, academicYearId);
        return new StudentSummaryResponse(
                asInt(row, "total_submitted"),
                asInt(row, "total_tasks"),
                asInt(row, "total_late")
        );
    }

    private SubmissionDonutResponse buildStudentDonut(UUID userId, UUID academicYearId) {
        Map<String, Object> row = dashboardRepository.findStudentDonut(userId, academicYearId);
        int onTime = asInt(row, "on_time_count");
        int late = asInt(row, "late_count");
        int missed = asInt(row, "missed_count");
        Double avgScore = asDoubleOrNull(row, "avg_score");
        int total = onTime + late + missed;

        int onTimePct = total == 0 ? 0 : Math.round(onTime * 100f / total);
        int latePct = total == 0 ? 0 : Math.round(late * 100f / total);
        int missedPct = total == 0 ? 0 : 100 - onTimePct - latePct;
        if (missedPct < 0) {
            latePct += missedPct;
            missedPct = 0;
        }

        List<DonutSegmentResponse> data = List.of(
                new DonutSegmentResponse("MISSED", "Missed", missed, missedPct),
                new DonutSegmentResponse("ON_TIME", "On Time", onTime, onTimePct),
                new DonutSegmentResponse("LATE", "Late", late, latePct)
        );
        return new SubmissionDonutResponse("Submission Trends", avgScore, data);
    }

    private WeeklyVsRequiredResponse buildWeeklyVsRequired(UUID userId, UUID academicYearId, WeekRange week, StudentInfoResponse info) {
        List<Map<String, Object>> rows = dashboardRepository.findAcademicYearClassroomProgress(
                userId, academicYearId, week.start(), week.end());
        List<WeeklyVsRequiredPointResponse> data = new ArrayList<>(rows.size());
        for (Map<String, Object> r : rows) {
            UUID cid = asUuid(r, "classroom_id");
            ClassroomMeta meta = cid != null && cid.equals(info.getClassroomId())
                    ? new ClassroomMeta(info.getClassName(), info.getClassroomAbbre())
                    : resolveClassroom(cid);
            data.add(new WeeklyVsRequiredPointResponse(
                    cid,
                    meta.name(),
                    meta.abbre(),
                    asInt(r, "average_score"),
                    asInt(r, "required_progress"),
                    asInt(r, "submission_breakdown")
            ));
        }
        return new WeeklyVsRequiredResponse(
                "Weekly vs Required Progress",
                "Class",
                "Progress",
                List.of(
                        new LegendItemResponse("averageScore", "Avg. Score"),
                        new LegendItemResponse("requiredProgress", "Required Progress"),
                        new LegendItemResponse("submissionBreakdown", "Submission Breakdown")
                ),
                data
        );
    }

    // ============================================================
    // Shared trend builder
    // ============================================================

    private SubmissionTrendResponse buildSubmissionTrend(List<Map<String, Object>> rows) {
        int[] onTime = new int[7];
        int[] late = new int[7];
        for (Map<String, Object> r : rows) {
            int dow = asInt(r, "iso_dow"); // 1..7 (Mon..Sun)
            if (dow < 1 || dow > 7) continue;
            onTime[dow - 1] = asInt(r, "on_time");
            late[dow - 1] = asInt(r, "late_submission");
        }
        List<SubmissionTrendPointResponse> data = new ArrayList<>(7);
        for (int i = 0; i < 7; i++) {
            data.add(new SubmissionTrendPointResponse(WEEKDAY_LABELS.get(i), onTime[i], late[i]));
        }
        return new SubmissionTrendResponse(
                "Submission Trend",
                "Day",
                "Submissions",
                List.of(
                        new LegendItemResponse("onTime", "On-Time"),
                        new LegendItemResponse("lateSubmission", "Late Submission")
                ),
                data
        );
    }

    // ============================================================
    // Helpers
    // ============================================================

    private UUID resolveAcademicYearId(UserResponse me, User user) {
        if (user.getAcademicYearId() != null) {
            return user.getAcademicYearId();
        }
        if (me.getActiveAcademicYearId() != null && me.getActiveAcademicYearId().getAcademicYearId() != null) {
            return me.getActiveAcademicYearId().getAcademicYearId();
        }
        return null;
    }

    private ClassroomMeta resolveClassroom(UUID classroomId) {
        if (classroomId == null) return new ClassroomMeta(null, null);
        try {
            Classroom classroom = classroomService.getClassroomById(classroomId);
            if (classroom == null) return new ClassroomMeta(null, null);
            return new ClassroomMeta(classroom.getClassName(), classroom.getClassroomAbbre());
        } catch (Exception e) {
            log.warn("Failed to resolve classroom {}: {}", classroomId, e.getMessage());
            return new ClassroomMeta(null, null);
        }
    }

    private WeekRange currentIsoWeek(String timeZone) {
        ZoneId tz;
        try {
            tz = ZoneId.of(Optional.ofNullable(timeZone).filter(s -> !s.isBlank()).orElse("UTC"));
        } catch (Exception e) {
            tz = ZoneId.of("UTC");
        }
        LocalDate monday = LocalDate.now(tz).with(DayOfWeek.MONDAY);
        Instant start = monday.atStartOfDay(tz).toInstant();
        Instant end = monday.plusDays(7).atStartOfDay(tz).toInstant();
        return new WeekRange(start, end);
    }

    private MonthRange currentMonth(String timeZone) {
        ZoneId tz;
        try {
            tz = ZoneId.of(Optional.ofNullable(timeZone).filter(s -> !s.isBlank()).orElse("UTC"));
        } catch (Exception e) {
            tz = ZoneId.of("UTC");
        }
        LocalDate firstDay = LocalDate.now(tz).withDayOfMonth(1);
        Instant start = firstDay.atStartOfDay(tz).toInstant();
        Instant end = firstDay.plusMonths(1).atStartOfDay(tz).toInstant();
        return new MonthRange(start, end);
    }

    private static int asInt(Map<String, Object> row, String key) {
        if (row == null) return 0;
        Object v = row.get(key);
        if (v == null) return 0;
        if (v instanceof Number n) return n.intValue();
        try { return Integer.parseInt(v.toString()); } catch (Exception e) { return 0; }
    }

    private static double rate(int value, int total) {
        if (total == 0) return 0.0;
        return roundToTwo(Math.max(0.0, Math.min(100.0, value * 100.0 / total)));
    }

    private static String changeDirection(double delta) {
        if (delta > 0) return "INCREASE";
        if (delta < 0) return "DECREASE";
        return "NO_CHANGE";
    }

    private static Integer asIntegerOrNull(Map<String, Object> row, String key) {
        if (row == null) return null;
        Object v = row.get(key);
        if (v == null) return null;
        if (v instanceof Number n) return n.intValue();
        try { return Integer.parseInt(v.toString()); } catch (Exception e) { return null; }
    }

    private static Double asDouble(Map<String, Object> row, String key) {
        Double value = asDoubleOrNull(row, key);
        return value == null ? 0.0 : roundToTwo(value);
    }

    private static Double asDoubleOrNull(Map<String, Object> row, String key) {
        if (row == null) return null;
        Object v = row.get(key);
        if (v == null) return null;
        if (v instanceof BigDecimal bd) return bd.doubleValue();
        if (v instanceof Number n) return n.doubleValue();
        try { return Double.parseDouble(v.toString()); } catch (Exception e) { return null; }
    }

    private static Double percentage(int count, int total) {
        if (total == 0) return 0.0;
        return roundToTwo(Math.max(0.0, Math.min(100.0, count * 100.0 / total)));
    }

    private static int percentageInt(int count, int total) {
        if (total == 0) return 0;
        return Math.max(0, Math.min(100, Math.round(count * 100f / total)));
    }

    private static Double roundToTwo(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private static UUID asUuid(Map<String, Object> row, String key) {
        if (row == null) return null;
        Object v = row.get(key);
        if (v == null) return null;
        if (v instanceof UUID u) return u;
        try { return UUID.fromString(v.toString()); } catch (Exception e) { return null; }
    }

    private static String asString(Map<String, Object> row, String key) {
        if (row == null) return null;
        Object v = row.get(key);
        return v == null ? null : v.toString();
    }

    private static Instant asInstant(Map<String, Object> row, String key) {
        if (row == null) return null;
        Object v = row.get(key);
        if (v == null) return null;
        if (v instanceof Instant i) return i;
        if (v instanceof java.sql.Timestamp t) return t.toInstant();
        if (v instanceof java.util.Date d) return d.toInstant();
        try { return Instant.parse(v.toString()); } catch (Exception e) { return null; }
    }

    private static AssessmentStatus parseAssessmentStatus(String s) {
        if (s == null) return null;
        try { return AssessmentStatus.valueOf(s); } catch (Exception e) { return null; }
    }

    private record ClassroomMeta(String name, String abbre) {}
    private record WeekRange(Instant start, Instant end) {}
    private record MonthRange(Instant start, Instant end) {}
    private record TeacherContext(UUID teacherId, WeekRange week) {}
    private record StudentContext(UUID userId, UUID academicYearId, WeekRange week, MonthRange month, User user) {}
}
