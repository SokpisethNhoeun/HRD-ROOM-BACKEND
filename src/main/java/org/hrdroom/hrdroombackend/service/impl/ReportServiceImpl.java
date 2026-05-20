package org.hrdroom.hrdroombackend.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.client.ClassroomClient;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.model.entity.Assessment;
import org.hrdroom.hrdroombackend.model.entity.AssessmentAssign;
import org.hrdroom.hrdroombackend.model.entity.Report;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.hrdroom.hrdroombackend.model.enumeration.ReportType;
import org.hrdroom.hrdroombackend.model.enumeration.SubmissionStatus;
import org.hrdroom.hrdroombackend.model.request.ClassBasedReportRequest;
import org.hrdroom.hrdroombackend.model.request.ReportUpdateRequest;
import org.hrdroom.hrdroombackend.model.request.TaskBasedReportRequest;
import org.hrdroom.hrdroombackend.model.response.ExternalApiResponse;
import org.hrdroom.hrdroombackend.model.response.ReportCreateResponse;
import org.hrdroom.hrdroombackend.model.response.ReportDetailResponse;
import org.hrdroom.hrdroombackend.model.response.ReportListItemResponse;
import org.hrdroom.hrdroombackend.model.response.ReportListResponse;
import org.hrdroom.hrdroombackend.model.response.ReportSummaryResponse;
import org.hrdroom.hrdroombackend.model.response.StudentScoreRow;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.repository.AssessmentAssignRepository;
import org.hrdroom.hrdroombackend.repository.AssessmentRepository;
import org.hrdroom.hrdroombackend.repository.ReportRepository;
import org.hrdroom.hrdroombackend.repository.SubmissionRepository;
import org.hrdroom.hrdroombackend.repository.UserRepository;
import org.hrdroom.hrdroombackend.service.ReportService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private static final int TOP_PERFORMERS_LIMIT = 5;
    private static final int AT_RISK_LIMIT = 3;
    private static final int AT_RISK_THRESHOLD = 70;
    private static final DateTimeFormatter PERIOD_FORMATTER =
            DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);

    private final ReportRepository reportRepository;
    private final SubmissionRepository submissionRepository;
    private final AssessmentRepository assessmentRepository;
    private final AssessmentAssignRepository assessmentAssignRepository;
    private final ClassroomClient classroomClient;
    private final UserAuthenticated userAuthenticated;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    @Override
    public ReportCreateResponse generateClassBasedReport(ClassBasedReportRequest request) {
        UUID userId = userAuthenticated.getCurrentUser().getUserId();
        Instant start = toStartInstant(request.getStartDate());
        Instant end = toEndInstant(request.getEndDate());

        Map<String, Object> reportData = buildClassBasedData(
                request.getTitle(), request.getClassroomIds(),
                request.getStartDate(), request.getEndDate(), start, end);

        Report report = Report.builder()
                .title(request.getTitle())
                .reportType(ReportType.CLASS)
                .reportData(writeJson(reportData))
                .startDate(start)
                .endDate(end)
                .generatedAt(Instant.now())
                .userId(userId)
                .assessmentId(null)
                .classroomId(request.getClassroomIds().get(0))
                .subjectId(request.getSubjectId())
                .build();

        Report saved = reportRepository.insert(report);
        linkClassrooms(saved.getReportId(), request.getClassroomIds());

        return toCreateResponse(saved, "Class based report generated successfully");
    }

    @Override
    public ReportCreateResponse generateTaskBasedReport(TaskBasedReportRequest request) {
        UUID userId = userAuthenticated.getCurrentUser().getUserId();
        Assessment assessment = assessmentRepository.findById(request.getAssessmentId());
        if (assessment == null) {
            throw new ResourceNotFoundException("Assessment not found: " + request.getAssessmentId());
        }
        Instant start = toStartInstant(request.getStartDate());
        Instant end = toEndInstant(request.getEndDate());

        Map<String, Object> reportData = buildTaskBasedData(
                request.getTitle(), assessment, request.getClassroomIds(),
                request.getStartDate(), request.getEndDate());

        Report report = Report.builder()
                .title(request.getTitle())
                .reportType(ReportType.ASSESSMENT)
                .reportData(writeJson(reportData))
                .startDate(start)
                .endDate(end)
                .generatedAt(Instant.now())
                .userId(userId)
                .assessmentId(request.getAssessmentId())
                .classroomId(request.getClassroomIds().get(0))
                .subjectId(assessment.getSubjectId())
                .build();

        Report saved = reportRepository.insert(report);
        linkClassrooms(saved.getReportId(), request.getClassroomIds());

        return toCreateResponse(saved, "Task based report generated successfully");
    }

    @Override
    public ReportListResponse getReports(ReportType type, int page, int size) {
        int safeSize = size <= 0 ? 10 : size;
        int safePage = Math.max(page - 1, 0);
        int offset = safePage * safeSize;


        List<Report> reports = type == ReportType.ALL
                ? reportRepository.findAll(offset, safeSize)
                : reportRepository.findByType(type, offset, safeSize);

        ReportSummaryResponse summary = reportRepository.findSummary();

        List<ReportListItemResponse> items = reports.stream()
                .map(this::toListItemResponse)
                .toList();

        return ReportListResponse.builder()
                .summary(summary)
                .reports(items)
                .build();
    }

    @Override
    public ReportDetailResponse getReportById(UUID reportId) {
        Report report = reportRepository.findById(reportId);
        if (report == null) {
            throw new ResourceNotFoundException("Report not found: " + reportId);
        }
        Object parsed = readJson(report.getReportData());
        return toDetailResponse(report, parsed);
    }

    @Override
    public ReportCreateResponse updateReport(UUID reportId, ReportUpdateRequest request) {
        Report existing = reportRepository.findById(reportId);
        if (existing == null) {
            throw new ResourceNotFoundException("Report not found: " + reportId);
        }
        reportRepository.updateTitle(reportId, request.getTitle());
        existing.setTitle(request.getTitle());
        return toCreateResponse(existing, "Report updated successfully");
    }

    @Override
    public ReportCreateResponse regenerateReport(UUID reportId) {
        Report existing = reportRepository.findById(reportId);
        if (existing == null) {
            throw new ResourceNotFoundException("Report not found: " + reportId);
        }
        List<UUID> classroomIds = reportRepository.findClassroomIdsByReportId(reportId);
        ZoneId zone = ZoneId.systemDefault();
        LocalDate startDate = existing.getStartDate().atZone(zone).toLocalDate();
        LocalDate endDate = existing.getEndDate().atZone(zone).toLocalDate();

        Map<String, Object> reportData;
        String message;
        if (existing.getReportType() == ReportType.ASSESSMENT) {
            Assessment assessment = assessmentRepository.findById(existing.getAssessmentId());
            if (assessment == null) {
                throw new ResourceNotFoundException("Assessment not found: " + existing.getAssessmentId());
            }
            reportData = buildTaskBasedData(existing.getTitle(), assessment, classroomIds, startDate, endDate);
            message = "Task based report regenerated successfully";
        } else {
            reportData = buildClassBasedData(existing.getTitle(), classroomIds,
                    startDate, endDate, existing.getStartDate(), existing.getEndDate());
            message = "Class based report regenerated successfully";
        }

        Instant now = Instant.now();
        String json = writeJson(reportData);
        reportRepository.updateReportData(reportId, json, now);
        existing.setReportData(json);
        existing.setGeneratedAt(now);
        return toCreateResponse(existing, message);
    }

    @Override
    public void deleteReport(UUID reportId) {
        Report existing = reportRepository.findById(reportId);
        if (existing == null) {
            throw new ResourceNotFoundException("Report not found: " + reportId);
        }
        reportRepository.softDelete(reportId);
    }

    // ---- helpers ----

    private void linkClassrooms(UUID reportId, List<UUID> classroomIds) {
        if (classroomIds == null) return;
        for (UUID cid : classroomIds) {
            reportRepository.insertClassroomLink(reportId, cid);
        }
    }

    private Instant toStartInstant(LocalDate date) {
        return date.atStartOfDay(ZoneId.systemDefault()).toInstant();
    }

    private Instant toEndInstant(LocalDate date) {
        return date.atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant();
    }

    private String writeJson(Object data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize report data", e);
        }
    }

    private Object readJson(String json) {
        if (json == null) return null;
        try {
            return objectMapper.readValue(json, Object.class);
        } catch (Exception e) {
            return null;
        }
    }

    // ---- analytics: task-based ----

    private Map<String, Object> buildTaskBasedData(String title, Assessment assessment, List<UUID> classroomIds,
                                                  LocalDate startDate, LocalDate endDate) {
        Map<UUID, UserResponse> rosterById = fetchRoster(classroomIds);
        Set<UUID> rosterIds = rosterById.keySet();
        int totalStudents = rosterIds.size();

        List<StudentScoreRow> scores = submissionRepository
                .findScoresByAssessmentId(assessment.getAssessmentId()).stream()
                .filter(row -> rosterIds.contains(row.getUserId()))
                .toList();

        int totalSubmitted = scores.size();
        int late = (int) scores.stream().filter(r -> r.getStatus() == SubmissionStatus.LATE).count();
        int onTime = totalSubmitted - late;
        int missing = Math.max(0, totalStudents - totalSubmitted);

        double averageScore = scores.stream()
                .filter(r -> r.getScore() != null)
                .mapToDouble(r -> r.getScore().doubleValue())
                .average().orElse(0.0);
        int submissionRate = totalStudents == 0 ? 0 : (int) Math.round(100.0 * totalSubmitted / totalStudents);
        int maxScore = assessment.getMaxScore() == null ? 0 : assessment.getMaxScore();

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalStudents", totalStudents);
        summary.put("totalSubmitted", totalSubmitted);
        summary.put("totalSubmissionRate", submissionRate);
        summary.put("averageScore", (int) Math.round(averageScore));
        summary.put("onTime", onTime);
        summary.put("late", late);
        summary.put("missing", missing);

        Map<String, Object> submissionStatus = new LinkedHashMap<>();
        submissionStatus.put("title", "On-Time, Late, and Missing Submission");
        submissionStatus.put("total", totalSubmitted);
        submissionStatus.put("data", List.of(
                statusRow("ON_TIME", "On-Time", onTime, totalSubmitted),
                statusRow("LATE", "Late", late, totalSubmitted),
                statusRow("MISSING", "Missing", missing, totalSubmitted)
        ));

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("reportType", "TASK_BASED");
        data.put("reportTitle", title);
        data.put("viewingLabel", "Assessment Performance");
        data.put("classrooms", buildClassroomsBlock(classroomIds));
        data.put("summary", summary);
        data.put("averageViews", buildAverageViews(scores, totalStudents));
        data.put("submissionStatus", submissionStatus);

        Map<String, Object> top = new LinkedHashMap<>();
        top.put("title", "Top Performers");
        top.put("label", "HIGH ACHIEVEMENT");
        top.put("data", buildTopPerformers(scores, rosterById, maxScore));
        data.put("topPerformers", top);

        Map<String, Object> atRisk = new LinkedHashMap<>();
        atRisk.put("title", "At-Risk Students");
        atRisk.put("riskThreshold", 70);
        atRisk.put("data", buildAtRiskStudents(scores, rosterById, maxScore));
        data.put("atRiskStudents", atRisk);

        return data;
    }

    private List<Map<String, Object>> buildClassroomsBlock(List<UUID> classroomIds) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (classroomIds == null) return result;
        for (UUID cid : classroomIds) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("classroomId", cid);
            entry.put("className", "Classroom " + cid.toString().substring(0, 8));
            result.add(entry);
        }
        return result;
    }

    // ---- analytics: class-based ----

    private Map<String, Object> buildClassBasedData(String title, List<UUID> classroomIds,
                                                   LocalDate startDate, LocalDate endDate,
                                                   Instant start, Instant end) {
        int overallTotalStudents = 0;
        int overallSubmissions = 0;
        int overallOnTime = 0;
        int overallLate = 0;
        int overallMissing = 0;
        double overallScoreSum = 0.0;
        int overallScoreCount = 0;

        List<Map<String, Object>> classroomsMeta = new ArrayList<>();
        List<Map<String, Object>> scoreAnalysisData = new ArrayList<>();
        List<Map<String, Object>> classComparisonData = new ArrayList<>();
        List<Map<String, Object>> submissionBreakdownData = new ArrayList<>();
        List<Map<String, Object>> submissionBreakdownDataMulti = new ArrayList<>();

        for (UUID classroomId : classroomIds) {
            Map<UUID, UserResponse> roster = fetchClassroomRoster(classroomId);
            int totalStudents = roster.size();

            List<AssessmentAssign> assigns = assessmentAssignRepository.findByClassroomId(classroomId);

            List<StudentScoreRow> classScores = new ArrayList<>();
            for (AssessmentAssign assign : assigns) {
                List<StudentScoreRow> rows = submissionRepository
                        .findScoresByAssessmentIdInRange(assign.getAssessmentId(), start, end)
                        .stream()
                        .filter(row -> roster.containsKey(row.getUserId()))
                        .toList();
                classScores.addAll(rows);
            }

            int submitted = classScores.size();
            int late = (int) classScores.stream().filter(r -> r.getStatus() == SubmissionStatus.LATE).count();
            int onTime = submitted - late;
            int missing = Math.max(0, totalStudents - submitted);

            double scoreSum = classScores.stream()
                    .filter(r -> r.getScore() != null)
                    .mapToDouble(r -> r.getScore().doubleValue())
                    .sum();
            long scoreCount = classScores.stream().filter(r -> r.getScore() != null).count();
            int avgScore = scoreCount == 0 ? 0 : (int) Math.round(scoreSum / scoreCount);
            int submissionRate = totalStudents == 0 ? 0 : (int) Math.round(100.0 * submitted / totalStudents);

            String className = "Classroom " + classroomId.toString().substring(0, 8);

            Map<String, Object> meta = new LinkedHashMap<>();
            meta.put("classroomId", classroomId);
            meta.put("className", className);
            meta.put("totalStudents", totalStudents);
            classroomsMeta.add(meta);

            Map<String, Object> sa = new LinkedHashMap<>();
            sa.put("classroomId", classroomId);
            sa.put("className", className);
            sa.put("averageScore", avgScore);
            sa.put("secondAverageScore", avgScore);
            sa.put("submissionBreakdown", submitted);
            scoreAnalysisData.add(sa);

            Map<String, Object> cc = new LinkedHashMap<>();
            cc.put("classroomId", classroomId);
            cc.put("className", className);
            cc.put("submitted", submitted);
            cc.put("totalStudents", totalStudents);
            cc.put("onTime", onTime);
            cc.put("late", late);
            cc.put("missing", missing);
            cc.put("submissionRate", submissionRate);
            classComparisonData.add(cc);

            int sbOnTime = submitted == 0 ? 0 : (int) Math.round(100.0 * onTime / submitted);
            int sbLate = submitted == 0 ? 0 : (int) Math.round(100.0 * late / submitted);
            int sbMissing = totalStudents == 0 ? 0 : (int) Math.round(100.0 * missing / totalStudents);

            Map<String, Object> sb = new LinkedHashMap<>();
            sb.put("className", className);
            sb.put("onTime", sbOnTime);
            sb.put("late", sbLate);
            sb.put("missing", sbMissing);
            submissionBreakdownData.add(sb);

            Map<String, Object> sbMulti = new LinkedHashMap<>();
            sbMulti.put("classroomId", classroomId);
            sbMulti.put("className", className);
            sbMulti.put("onTime", sbOnTime);
            sbMulti.put("late", sbLate);
            sbMulti.put("missing", sbMissing);
            submissionBreakdownDataMulti.add(sbMulti);

            overallTotalStudents += totalStudents;
            overallSubmissions += submitted;
            overallOnTime += onTime;
            overallLate += late;
            overallMissing += missing;
            overallScoreSum += scoreSum;
            overallScoreCount += scoreCount;
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalStudents", overallTotalStudents);
        summary.put("totalSubmissions", overallSubmissions);
        summary.put("submissionRate", overallTotalStudents == 0 ? 0 : (int) Math.round(100.0 * overallSubmissions / overallTotalStudents));
        summary.put("averageScore", overallScoreCount == 0 ? 0 : (int) Math.round(overallScoreSum / overallScoreCount));
        summary.put("onTime", overallOnTime);
        summary.put("late", overallLate);
        summary.put("missing", overallMissing);

        return classroomIds.size() > 1
                ? buildMultiClassEnvelope(title, classroomsMeta, summary,
                        scoreAnalysisData, classComparisonData, submissionBreakdownDataMulti)
                : buildSingleClassEnvelope(title, startDate, endDate, summary,
                        scoreAnalysisData, classComparisonData, submissionBreakdownData);
    }

    private Map<String, Object> buildSingleClassEnvelope(String title, LocalDate startDate, LocalDate endDate,
                                                         Map<String, Object> summary,
                                                         List<Map<String, Object>> scoreAnalysisData,
                                                         List<Map<String, Object>> classComparisonData,
                                                         List<Map<String, Object>> submissionBreakdownData) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("reportTitle", "Reports - " + title);
        data.put("viewingLabel", "All Classes Overview");
        data.put("period", buildPeriod(startDate, endDate));
        data.put("summary", summary);

        Map<String, Object> scoreAnalysis = new LinkedHashMap<>();
        scoreAnalysis.put("title", "Score Analysis");
        scoreAnalysis.put("xLabel", "Class");
        scoreAnalysis.put("yLabel", "Score / Submission");
        scoreAnalysis.put("data", scoreAnalysisData);
        data.put("scoreAnalysis", scoreAnalysis);

        Map<String, Object> classComparison = new LinkedHashMap<>();
        classComparison.put("title", "Class Comparison");
        classComparison.put("data", classComparisonData);
        data.put("classComparison", classComparison);

        Map<String, Object> submissionBreakdown = new LinkedHashMap<>();
        submissionBreakdown.put("title", "Submission Breakdown by Class");
        submissionBreakdown.put("xLabel", "Percentage");
        submissionBreakdown.put("yLabel", "Class");
        submissionBreakdown.put("data", submissionBreakdownData);
        data.put("submissionBreakdownByClass", submissionBreakdown);

        return data;
    }

    private Map<String, Object> buildMultiClassEnvelope(String title,
                                                        List<Map<String, Object>> classroomsMeta,
                                                        Map<String, Object> summary,
                                                        List<Map<String, Object>> scoreAnalysisData,
                                                        List<Map<String, Object>> classComparisonData,
                                                        List<Map<String, Object>> submissionBreakdownDataMulti) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("reportType", "CLASS_BASED");
        data.put("viewMode", "MULTI_CLASS_COMPARISON");
        data.put("reportTitle", "Reports - " + title);
        data.put("viewingLabel", "All Classes Overview");
        data.put("classrooms", classroomsMeta);
        data.put("summary", summary);

        Map<String, Object> scoreAnalysis = new LinkedHashMap<>();
        scoreAnalysis.put("title", "Score Analysis");
        scoreAnalysis.put("xLabel", "Class");
        scoreAnalysis.put("yLabel", "Score / Submission");
        scoreAnalysis.put("data", scoreAnalysisData);
        data.put("scoreAnalysis", scoreAnalysis);

        Map<String, Object> classComparison = new LinkedHashMap<>();
        classComparison.put("title", "Class Comparison");
        classComparison.put("data", classComparisonData);
        data.put("classComparison", classComparison);

        Map<String, Object> submissionBreakdown = new LinkedHashMap<>();
        submissionBreakdown.put("title", "Submission Breakdown by Class");
        submissionBreakdown.put("xLabel", "Percentage");
        submissionBreakdown.put("yLabel", "Class");
        submissionBreakdown.put("data", submissionBreakdownDataMulti);
        data.put("submissionBreakdownByClass", submissionBreakdown);

        return data;
    }

    // ---- analytics helpers ----

    private Map<String, Object> buildPeriod(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> period = new LinkedHashMap<>();
        period.put("month", startDate.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH));
        period.put("year", startDate.getYear());
        period.put("startDate", startDate.toString());
        period.put("endDate", endDate.toString());
        return period;
    }

    private Map<UUID, UserResponse> fetchRoster(List<UUID> classroomIds) {
        Map<UUID, UserResponse> merged = new HashMap<>();
        for (UUID cid : classroomIds) {
            merged.putAll(fetchClassroomRoster(cid));
        }
        return merged;
    }

    private Map<UUID, UserResponse> fetchClassroomRoster(UUID classroomId) {
        try {
            return userRepository.findStudentsByClassroomId(classroomId).stream()
                    .filter(u -> u.getUserId() != null)
                    .collect(Collectors.toMap(
                            User::getUserId,
                            u -> UserResponse.builder()
                                    .userId(u.getUserId())
                                    .firstName(u.getFirstName())
                                    .lastName(u.getLastName())
                                    .build(),
                            (a, b) -> a));
        } catch (Exception e) {
            return new HashMap<>();
        }
    }

    private Map<String, Object> buildAverageViews(List<StudentScoreRow> scores, int totalStudents) {
        int b90 = 0, b80 = 0, b70 = 0, b60 = 0, blow = 0;
        for (StudentScoreRow row : scores) {
            if (row.getScore() == null) continue;
            double s = row.getScore().doubleValue();
            if (s >= 90) b90++;
            else if (s >= 80) b80++;
            else if (s >= 70) b70++;
            else if (s >= 60) b60++;
            else blow++;
        }
        List<Map<String, Object>> data = new ArrayList<>();
        data.add(rangeRow("90-100", b90, totalStudents));
        data.add(rangeRow("80-89", b80, totalStudents));
        data.add(rangeRow("70-79", b70, totalStudents));
        data.add(rangeRow("60-69", b60, totalStudents));
        data.add(rangeRow("60>", blow, totalStudents));

        Map<String, Object> dist = new LinkedHashMap<>();
        dist.put("title", "Average views");
        dist.put("xLabel", "Score Range");
        dist.put("yLabel", "Number of Students");
        dist.put("data", data);
        return dist;
    }

    private Map<String, Object> rangeRow(String range, int count, int totalStudents) {
        int percentage = totalStudents == 0 ? 0 : (int) Math.round(100.0 * count / totalStudents);
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("range", range);
        row.put("count", count);
        row.put("percentage", percentage);
        return row;
    }

    private Map<String, Object> statusRow(String status, String label, int count, int total) {
        double percentage = total == 0 ? 0 : Math.round(10000.0 * count / total) / 100.0;
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("status", status);
        row.put("label", label);
        row.put("count", count);
        row.put("percentage", percentage);
        return row;
    }

    private List<Map<String, Object>> buildTopPerformers(List<StudentScoreRow> scores,
                                                        Map<UUID, UserResponse> rosterById,
                                                        int maxScore) {
        List<StudentScoreRow> sorted = scores.stream()
                .filter(r -> r.getScore() != null)
                .sorted(Comparator.comparing(StudentScoreRow::getScore).reversed())
                .limit(TOP_PERFORMERS_LIMIT)
                .toList();
        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 0; i < sorted.size(); i++) {
            StudentScoreRow row = sorted.get(i);
            int score = row.getScore().intValue();
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("studentId", row.getUserId());
            entry.put("studentName", studentName(rosterById.get(row.getUserId())));
            entry.put("score", score);
            entry.put("percentage", toPercentage(score, maxScore));
            entry.put("rank", i + 1);
            result.add(entry);
        }
        return result;
    }

    private List<Map<String, Object>> buildAtRiskStudents(List<StudentScoreRow> scores,
                                                         Map<UUID, UserResponse> rosterById,
                                                         int maxScore) {
        return scores.stream()
                .filter(r -> r.getScore() != null)
                .filter(r -> r.getScore().doubleValue() < AT_RISK_THRESHOLD)
                .sorted(Comparator.comparing(StudentScoreRow::getScore))
                .limit(AT_RISK_LIMIT)
                .map(r -> {
                    int score = r.getScore().intValue();
                    Map<String, Object> entry = new LinkedHashMap<>();
                    entry.put("studentId", r.getUserId());
                    entry.put("studentName", studentName(rosterById.get(r.getUserId())));
                    entry.put("score", score);
                    entry.put("percentage", toPercentage(score, maxScore));
                    entry.put("riskReason", "LOW_SCORE");
                    return entry;
                })
                .collect(Collectors.toList());
    }

    private int toPercentage(int score, int maxScore) {
        if (maxScore <= 0) return 0;
        return (int) Math.round(100.0 * score / maxScore);
    }

    private String studentName(UserResponse user) {
        if (user == null) return "";
        String first = Objects.toString(user.getFirstName(), "");
        String last = Objects.toString(user.getLastName(), "");
        return (first + " " + last).trim();
    }

    // ---- response mapping ----

    private ReportListItemResponse toListItemResponse(Report report) {
        if (report == null) return null;
        return ReportListItemResponse.builder()
                .reportId(report.getReportId())
                .reportName(report.getTitle())
                .reportType(report.getReportType())
                .displayType(toDisplayType(report.getReportType()))
                .period(toPeriod(report))
                .generatedAt(report.getGeneratedAt())
                .build();
    }

    private ReportDetailResponse toDetailResponse(Report report, Object parsedReportData) {
        if (report == null) return null;
        return ReportDetailResponse.builder()
                .reportId(report.getReportId())
                .reportName(report.getTitle())
                .reportType(report.getReportType())
                .displayType(toDisplayType(report.getReportType()))
                .startDate(report.getStartDate())
                .endDate(report.getEndDate())
                .generatedAt(report.getGeneratedAt())
                .reportData(parsedReportData)
                .build();
    }

    private ReportCreateResponse toCreateResponse(Report report, String message) {
        if (report == null) return null;
        return ReportCreateResponse.builder()
                .message(message)
                .reportId(report.getReportId())
                .reportType(report.getReportType())
                .displayType(toDisplayType(report.getReportType()))
                .generatedAt(report.getGeneratedAt())
                .build();
    }

    private String toDisplayType(ReportType type) {
        if (type == null) return null;
        return switch (type) {
            case ASSESSMENT -> "Task Based";
            case CLASS -> "Class Based";
            case ALL -> null;
        };
    }

    private String toPeriod(Report report) {
        if (report.getStartDate() == null || report.getEndDate() == null) return null;
        ZoneId zone = ZoneId.systemDefault();
        LocalDate start = report.getStartDate().atZone(zone).toLocalDate();
        LocalDate end = report.getEndDate().atZone(zone).toLocalDate();
        return PERIOD_FORMATTER.format(start) + " - " + PERIOD_FORMATTER.format(end);
    }
}
