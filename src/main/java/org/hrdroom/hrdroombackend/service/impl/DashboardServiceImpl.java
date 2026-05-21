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
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardServiceImpl implements DashboardService {

    private static final int AT_RISK_THRESHOLD = 70;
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

    // ============================================================
    // TEACHER
    // ============================================================

    @Override
    public TeacherDashboardResponse getTeacherDashboard() {
        UserResponse me = userAuthenticated.getCurrentUser();
        User user = userRepository.findUserById(me.getUserId());
        if (user == null) {
            throw new ResourceNotFoundException("Teacher not found");
        }
        UUID academicYearId = resolveAcademicYearId(me, user);

        WeekRange week = currentIsoWeek(user.getTimeZone());

        TeacherSummaryResponse summary = buildTeacherSummary(academicYearId);
        SubmissionTrendResponse trend = buildSubmissionTrend(
                dashboardRepository.findTeacherWeeklyTrend(academicYearId, week.start(), week.end()));
        List<RecentTaskResponse> recentTasks = buildRecentTasks(
                dashboardRepository.findRecentTasksByAcademicYear(academicYearId, RECENT_TASKS_LIMIT));
        List<CurrentTaskResponse> currentTasks = buildCurrentTasks(
                dashboardRepository.findCurrentTasksByAcademicYear(academicYearId, CURRENT_TASKS_LIMIT));
        List<StudentProgressResponse> studentProgress = buildStudentProgress(
                dashboardRepository.findAtRiskStudentsInAcademicYear(academicYearId, AT_RISK_STUDENTS_LIMIT));
        ReminderResponse reminder = buildReminder(dashboardRepository.findReminderForAcademicYear(academicYearId));

        return new TeacherDashboardResponse(summary, trend, recentTasks, studentProgress, currentTasks, reminder);
    }

    private TeacherSummaryResponse buildTeacherSummary(UUID academicYearId) {
        Map<String, Object> row = dashboardRepository.findTeacherSummary(academicYearId);
        int totalTasks = asInt(row, "total_tasks");
        int expected   = asInt(row, "expected_count");
        int submitted  = asInt(row, "submitted_count");
        int late       = asInt(row, "late_count");
        int atRisk     = asInt(row, "at_risk_count");

        int totalSubmissionRate = expected == 0 ? 0 : Math.round(submitted * 100f / expected);
        int lateSubmissionRate  = submitted == 0 ? 0 : Math.round(late * 100f / submitted);

        return new TeacherSummaryResponse(totalTasks, totalSubmissionRate, lateSubmissionRate, atRisk);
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
            String status = avg < AT_RISK_THRESHOLD ? "AT_RISK" : "ON_TRACK";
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
        UserResponse me = userAuthenticated.getCurrentUser();
        UUID userId = me.getUserId();
        User user = userRepository.findUserById(userId);
        if (user == null) {
            throw new ResourceNotFoundException("Student not found");
        }
        UUID academicYearId = resolveAcademicYearId(me, user);
        WeekRange week = currentIsoWeek(user.getTimeZone());

        StudentInfoResponse studentInfo = buildStudentInfo(user);
        StudentSummaryResponse summary = buildStudentSummary(userId, academicYearId);
        SubmissionDonutResponse donut = buildStudentDonut(userId, academicYearId);
        SubmissionTrendResponse trend = buildSubmissionTrend(
                dashboardRepository.findStudentWeeklyTrend(userId, academicYearId, week.start(), week.end()));
        WeeklyVsRequiredResponse weekly = buildWeeklyVsRequired(userId, academicYearId, week, studentInfo);
        List<ActivityLogResponse> activityLogs = activityLogService.getActivityLogs(userId, ACTIVITY_LOGS_LIMIT);

        return new StudentDashboardResponse(studentInfo, summary, donut, trend, weekly, activityLogs);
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

    private static int asInt(Map<String, Object> row, String key) {
        if (row == null) return 0;
        Object v = row.get(key);
        if (v == null) return 0;
        if (v instanceof Number n) return n.intValue();
        try { return Integer.parseInt(v.toString()); } catch (Exception e) { return 0; }
    }

    private static Double asDoubleOrNull(Map<String, Object> row, String key) {
        if (row == null) return null;
        Object v = row.get(key);
        if (v == null) return null;
        if (v instanceof BigDecimal bd) return bd.doubleValue();
        if (v instanceof Number n) return n.doubleValue();
        try { return Double.parseDouble(v.toString()); } catch (Exception e) { return null; }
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
}
