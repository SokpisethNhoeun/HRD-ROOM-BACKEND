package org.hrdroom.hrdroombackend.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.exception.BadRequestException;
import org.hrdroom.hrdroombackend.exception.ForbiddenAccessException;
import org.hrdroom.hrdroombackend.client.ClassroomClient;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.model.entity.Assessment;
import org.hrdroom.hrdroombackend.model.entity.AssessmentAssign;
import org.hrdroom.hrdroombackend.model.entity.Classroom;
import org.hrdroom.hrdroombackend.model.entity.Report;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.hrdroom.hrdroombackend.model.enumeration.ReportType;
import org.hrdroom.hrdroombackend.model.enumeration.SubmissionStatus;
import org.hrdroom.hrdroombackend.model.request.ClassBasedReportRequest;
import org.hrdroom.hrdroombackend.model.request.ReportUpdateRequest;
import org.hrdroom.hrdroombackend.model.request.TaskBasedReportRequest;
import org.hrdroom.hrdroombackend.model.response.ReportCreateResponse;
import org.hrdroom.hrdroombackend.model.response.ReportDetailResponse;
import org.hrdroom.hrdroombackend.model.response.ReportListItemResponse;
import org.hrdroom.hrdroombackend.model.response.ReportListResponse;
import org.hrdroom.hrdroombackend.model.response.ReportSummaryResponse;
import org.hrdroom.hrdroombackend.model.response.StudentScoreRow;
import org.hrdroom.hrdroombackend.model.response.SubjectResponse;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.repository.AssessmentAssignRepository;
import org.hrdroom.hrdroombackend.repository.AssessmentRepository;
import org.hrdroom.hrdroombackend.repository.ReportRepository;
import org.hrdroom.hrdroombackend.repository.SubjectDetailRepository;
import org.hrdroom.hrdroombackend.repository.SubmissionRepository;
import org.hrdroom.hrdroombackend.repository.UserRepository;
import org.hrdroom.hrdroombackend.service.ClassroomService;
import org.hrdroom.hrdroombackend.service.ReportService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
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
    private static final int AT_RISK_THRESHOLD = 49;
    private static final DateTimeFormatter PERIOD_FORMATTER =
            DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);

    private final ReportRepository reportRepository;
    private final SubmissionRepository submissionRepository;
    private final AssessmentRepository assessmentRepository;
    private final AssessmentAssignRepository assessmentAssignRepository;
    private final ClassroomClient classroomClient;
    private final ClassroomService classroomService;
    private final SubjectDetailRepository subjectDetailRepository;
    private final UserAuthenticated userAuthenticated;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    @Override
    @CacheEvict(value = "reports", allEntries = true)
    public ReportCreateResponse generateClassBasedReport(ClassBasedReportRequest request) {
        UUID userId = userAuthenticated.getCurrentUser().getUserId();
        validateClassrooms(request.getClassroomIds());
        List<UUID> selectedSubjectIds = resolveClassReportSubjectIds(userId, request.getSubjectIds(), true);
        Instant start = toStartInstant(request.getStartDate());
        Instant end = toEndInstant(request.getEndDate());

        Map<String, Object> reportData = buildClassBasedData(
                request.getTitle(), request.getClassroomIds(),
                request.getStartDate(), request.getEndDate(), start, end, selectedSubjectIds);

        Report report = Report.builder()
                .title(request.getTitle())
                .reportType(ReportType.CLASS)
                .reportData(writeJson(reportData))
                .startDate(start)
                .endDate(end)
                .generatedAt(Instant.now())
                .userId(userId)
                .assessmentId(null)
                .subjectId(null)
                .build();

        Report saved = reportRepository.insert(report);
        linkClassrooms(saved.getReportId(), request.getClassroomIds());

        return toCreateResponse(saved, "Class based report generated successfully");
    }

    @Override
    @CacheEvict(value = "reports", allEntries = true)
    public ReportCreateResponse generateTaskBasedReport(TaskBasedReportRequest request) {
        UUID userId = userAuthenticated.getCurrentUser().getUserId();
        Assessment assessment = requireOwnedAssessment(request.getAssessmentId(), userId);
        List<UUID> classroomIds = getAssignedClassroomIds(request.getAssessmentId());
        validateClassrooms(classroomIds);
        Instant start = toStartInstant(request.getStartDate());
        Instant end = toEndInstant(request.getEndDate());

        Map<String, Object> reportData = buildTaskBasedData(
                request.getTitle(), assessment, classroomIds,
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
                .subjectId(assessment.getSubjectId())
                .build();

        Report saved = reportRepository.insert(report);
        linkClassrooms(saved.getReportId(), classroomIds);

        return toCreateResponse(saved, "Task based report generated successfully");
    }

    @Override
    @Cacheable(value = "reports", key = "#type + '-' + #page + '-' + #size", unless = "#result == null")
    public ReportListResponse getReports(ReportType type, int page, int size) {
        int safeSize = size <= 0 ? 10 : size;
        int safePage = Math.max(page - 1, 0);
        int offset = safePage * safeSize;


        List<Report> reports = type == ReportType.ALL
                ? reportRepository.findAll(offset, safeSize)
                : reportRepository.findByType(type, offset, safeSize);

        ReportSummaryResponse summary = reportRepository.findSummary();

        long totalElements = type == ReportType.ALL
                ? reportRepository.countAll()
                : reportRepository.countByType(type);
        int totalPages = (int) Math.ceil((double) totalElements / safeSize);

        List<ReportListItemResponse> items = reports.stream()
                .map(this::toListItemResponse)
                .toList();

        return ReportListResponse.builder()
                .summary(summary)
                .reports(items)
                .totalElements(totalElements)
                .page(safePage + 1)
                .size(safeSize)
                .totalPages(totalPages)
                .build();
    }

    @Override
    @Cacheable(value = "report", key = "@userAuthenticated.currentUser.userId + '-' + #reportId", unless = "#result == null")
    public ReportDetailResponse getReportById(UUID reportId) {
        Report report = requireOwnedReport(reportId, "view");
        Object parsed = readJson(report.getReportData());
        return toDetailResponse(report, parsed);
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "reports", allEntries = true),
            @CacheEvict(value = "report", key = "@userAuthenticated.currentUser.userId + '-' + #reportId")
    })
    public ReportCreateResponse updateReport(UUID reportId, ReportUpdateRequest request) {
        Report existing = requireOwnedReport(reportId, "update");
        reportRepository.updateTitle(reportId, request.getTitle(), existing.getUserId());
        existing.setTitle(request.getTitle());
        return toCreateResponse(existing, "Report updated successfully");
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "reports", allEntries = true),
            @CacheEvict(value = "report", key = "@userAuthenticated.currentUser.userId + '-' + #reportId")
    })
    public ReportCreateResponse regenerateReport(UUID reportId) {
        Report existing = requireOwnedReport(reportId, "regenerate");
        List<UUID> classroomIds = reportRepository.findClassroomIdsByReportId(reportId);
        validateClassrooms(classroomIds);
        ZoneId zone = ZoneId.systemDefault();
        LocalDate startDate = existing.getStartDate().atZone(zone).toLocalDate();
        LocalDate endDate = existing.getEndDate().atZone(zone).toLocalDate();

        Map<String, Object> reportData;
        String message;
        if (existing.getReportType() == ReportType.ASSESSMENT) {
            Assessment assessment = requireOwnedAssessment(existing.getAssessmentId(), existing.getUserId());
            reportData = buildTaskBasedData(existing.getTitle(), assessment, classroomIds, startDate, endDate);
            message = "Task based report regenerated successfully";
        } else {
            List<UUID> selectedSubjectIds = readSelectedSubjectIds(existing.getReportData());
            selectedSubjectIds = resolveClassReportSubjectIds(existing.getUserId(), selectedSubjectIds, false);
            reportData = buildClassBasedData(existing.getTitle(), classroomIds,
                    startDate, endDate, existing.getStartDate(), existing.getEndDate(), selectedSubjectIds);
            message = "Class based report regenerated successfully";
        }

        Instant now = Instant.now();
        String json = writeJson(reportData);
        reportRepository.updateReportData(reportId, json, now, existing.getUserId());
        existing.setReportData(json);
        existing.setGeneratedAt(now);
        return toCreateResponse(existing, message);
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "reports", allEntries = true),
            @CacheEvict(value = "report", key = "@userAuthenticated.currentUser.userId + '-' + #reportId")
    })
    public void deleteReport(UUID reportId) {
        Report existing = requireOwnedReport(reportId, "delete");
        reportRepository.softDelete(reportId, existing.getUserId());
    }

    @Override
    public ReportListResponse getMyReports(ReportType type, int page, int size) {
        ReportListResponse list = getMyReportsList(type, page, size);
        list.setSummary(getMyReportsSummary());
        return list;
    }

    @Override
    public ReportSummaryResponse getMyReportsSummary() {
        UUID userId = userAuthenticated.getCurrentUser().getUserId();
        return reportRepository.findSummaryByUserId(userId);
    }

    @Override
    @Cacheable(value = "myReports", key = "@userAuthenticated.currentUser.userId + '-' + #type + '-' + #page + '-' + #size", unless = "#result == null")
    public ReportListResponse getMyReportsList(ReportType type, int page, int size) {
        UUID userId = userAuthenticated.getCurrentUser().getUserId();
        int safeSize = size <= 0 ? 10 : size;
        int safePage = Math.max(page - 1, 0);
        int offset = safePage * safeSize;

        List<Report> reports = type == ReportType.ALL
                ? reportRepository.findAllMy(offset, safeSize, userId)
                : reportRepository.findByTypeMy(type, offset, safeSize, userId);

        long totalElements = type == ReportType.ALL
                ? reportRepository.countAllMy(userId)
                : reportRepository.countByTypeMy(type, userId);
        int totalPages = (int) Math.ceil((double) totalElements / safeSize);

        List<ReportListItemResponse> items = reports.stream()
                .map(this::toListItemResponse)
                .toList();

        return ReportListResponse.builder()
                .reports(items)
                .totalElements(totalElements)
                .page(safePage + 1)
                .size(safeSize)
                .totalPages(totalPages)
                .build();
    }

    @Override
    public ReportDetailResponse getReportMeta(UUID reportId) {
        Report report = requireOwnedReport(reportId, "view");
        return toDetailResponse(report, null);
    }

    @Override
    public Object getReportSummary(UUID reportId) {
        return getReportDataPanel(reportId, "summary");
    }

    @Override
    public Object getReportTopPerformers(UUID reportId) {
        return getReportDataPanel(reportId, "topPerformers");
    }

    @Override
    public Object getReportAtRiskStudents(UUID reportId) {
        return getReportDataPanel(reportId, "atRiskStudents");
    }

    @Override
    public Object getReportScoreDistribution(UUID reportId) {
        return getReportDataPanel(reportId, "scoreDistribution");
    }

    @Override
    public Object getReportScoreAnalysis(UUID reportId) {
        return getReportDataPanel(reportId, "scoreAnalysis");
    }

    @Override
    public Object getReportClassComparison(UUID reportId) {
        return getReportDataPanel(reportId, "classComparison");
    }

    @Override
    public Object getReportSubmissionBreakdownByClass(UUID reportId) {
        return getReportDataPanel(reportId, "submissionBreakdownByClass");
    }

    private Object getReportDataPanel(UUID reportId, String panelKey) {
        Report report = requireOwnedReport(reportId, "view");
        Object data = readJson(report.getReportData());
        if (!(data instanceof Map<?, ?> map)) return null;
        return map.get(panelKey);
    }

    // ---- helpers ----

    private Report requireOwnedReport(UUID reportId, String action) {
        Report report = reportRepository.findById(reportId);
        if (report == null) {
            throw new ResourceNotFoundException("Report not found: " + reportId);
        }

        UUID currentUserId = userAuthenticated.getCurrentUser().getUserId();
        if (!Objects.equals(report.getUserId(), currentUserId)) {
            throw new ForbiddenAccessException("You do not have permission to " + action + " this report");
        }

        return report;
    }

    private Assessment requireAssessment(UUID assessmentId) {
        Assessment assessment = assessmentRepository.findById(assessmentId);
        if (assessment == null) {
            throw new ResourceNotFoundException("Assessment not found with id: " + assessmentId);
        }
        return assessment;
    }

    private Assessment requireOwnedAssessment(UUID assessmentId, UUID userId) {
        Assessment assessment = requireAssessment(assessmentId);
        if (!Objects.equals(assessment.getUserId(), userId)) {
            throw new ForbiddenAccessException("You do not have permission to generate a report for this assessment");
        }
        return assessment;
    }

    private List<UUID> getAssignedClassroomIds(UUID assessmentId) {
        List<UUID> classroomIds = assessmentAssignRepository.findByAssessmentId(assessmentId).stream()
                .map(AssessmentAssign::getClassroomId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (classroomIds.isEmpty()) {
            throw new BadRequestException("Assessment has no assigned classrooms");
        }
        return classroomIds;
    }

    private List<UUID> resolveClassReportSubjectIds(UUID teacherId, List<UUID> requestedSubjectIds,
                                                    boolean requireSelectionWhenMultiple) {
        List<UUID> teacherSubjectIds = subjectDetailRepository.findSubjectsByTeacherId(teacherId).stream()
                .map(SubjectResponse::getSubjectId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (teacherSubjectIds.isEmpty()) {
            throw new BadRequestException("Teacher has no assigned subjects");
        }

        List<UUID> selectedSubjectIds = normalizeSubjectIds(requestedSubjectIds);
        if (selectedSubjectIds.isEmpty()) {
            if (teacherSubjectIds.size() == 1) {
                return teacherSubjectIds;
            }
            if (requireSelectionWhenMultiple) {
                throw new BadRequestException("subjectIds is required when teacher has multiple subjects");
            }
            return teacherSubjectIds;
        }

        Set<UUID> teacherSubjectIdSet = new LinkedHashSet<>(teacherSubjectIds);
        boolean allAssignedToTeacher = selectedSubjectIds.stream().allMatch(teacherSubjectIdSet::contains);
        if (!allAssignedToTeacher) {
            throw new ForbiddenAccessException("You do not have permission to generate a report for one or more selected subjects");
        }
        return selectedSubjectIds;
    }

    private List<UUID> normalizeSubjectIds(List<UUID> subjectIds) {
        if (subjectIds == null) return List.of();
        if (subjectIds.stream().anyMatch(Objects::isNull)) {
            throw new BadRequestException("subjectIds must not contain null values");
        }
        return subjectIds.stream()
                .distinct()
                .toList();
    }

    private List<UUID> readSelectedSubjectIds(String reportData) {
        Object parsed = readJson(reportData);
        if (!(parsed instanceof Map<?, ?> map)) return List.of();
        Object rawSubjectIds = map.get("selectedSubjectIds");
        if (!(rawSubjectIds instanceof Collection<?> values)) return List.of();

        List<UUID> subjectIds = new ArrayList<>();
        for (Object value : values) {
            if (value instanceof UUID uuid) {
                subjectIds.add(uuid);
            } else if (value instanceof String text && !text.isBlank()) {
                subjectIds.add(UUID.fromString(text));
            }
        }
        return subjectIds;
    }

    private void validateClassrooms(List<UUID> classroomIds) {
        if (classroomIds == null || classroomIds.isEmpty()) return;
        for (UUID id : classroomIds) {
            if (id == null || classroomService.getClassroomById(id) == null) {
                throw new ResourceNotFoundException("Classroom not found with id: " + id);
            }
        }
    }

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

        Map<UUID, StudentScoreRow> latestByStudent = latestRowsByStudent(scores);
        List<StudentScoreRow> countedScores = new ArrayList<>(latestByStudent.values());

        int totalSubmitted = latestByStudent.size();
        int late = (int) countedScores.stream().filter(r -> r.getStatus() == SubmissionStatus.LATE).count();
        int onTime = totalSubmitted - late;
        int missing = Math.max(0, totalStudents - totalSubmitted);

        double averageScore = countedScores.stream()
                .filter(r -> r.getScore() != null)
                .mapToDouble(r -> r.getScore().doubleValue())
                .average().orElse(0.0);
        int submissionRate = percentage(totalSubmitted, totalStudents);

        Map<UUID, Double> studentScores = new LinkedHashMap<>();
        for (StudentScoreRow row : countedScores) {
            if (row.getScore() != null) {
                studentScores.put(row.getUserId(), row.getScore().doubleValue());
            }
        }
        Set<UUID> missingIds = new LinkedHashSet<>(rosterIds);
        missingIds.removeAll(latestByStudent.keySet());

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalStudents", totalStudents);
        summary.put("totalSubmitted", totalSubmitted);
        summary.put("totalSubmissionRate", submissionRate);
        summary.put("averageScore", (int) Math.round(averageScore));
        summary.put("onTime", onTime);
        summary.put("late", late);
        summary.put("missing", missing);

        UUID primaryClassroomId = (classroomIds == null || classroomIds.isEmpty()) ? null : classroomIds.get(0);

        return buildSingleDetailEnvelope(
                title, startDate, endDate, summary,
                singleClassroomBlock(primaryClassroomId),
                "TASK_BASED", "Assessment Performance",
                studentScores, missingIds, rosterById);
    }

    private Map<String, Object> singleClassroomBlock(UUID classroomId) {
        Map<String, Object> entry = new LinkedHashMap<>();
        if (classroomId == null) return entry;
        Classroom resolved = resolveClassroom(classroomId);
        entry.put("classroomId", classroomId);
        entry.put("className", resolved != null && resolved.getClassName() != null
                ? resolved.getClassName()
                : "Classroom " + classroomId.toString().substring(0, 8));
        entry.put("classroomAbbre", resolved != null ? resolved.getClassroomAbbre() : null);
        return entry;
    }

    private Classroom resolveClassroom(UUID id) {
        if (id == null) return null;
        try {
            return classroomService.getClassroomById(id);
        } catch (Exception e) {
            return null;
        }
    }

    private Map<String, Object> buildSingleDetailEnvelope(String title, LocalDate startDate, LocalDate endDate,
                                                          Map<String, Object> summary,
                                                          Map<String, Object> classroomBlock,
                                                          String reportType, String viewingLabel,
                                                          Map<UUID, Double> studentScores,
                                                          Set<UUID> missingIds,
                                                          Map<UUID, UserResponse> rosterById) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("period", buildPeriod(startDate, endDate));
        data.put("summary", summary);
        data.put("classroom", classroomBlock);
        data.put("reportType", reportType);
        data.put("reportTitle", title);
        data.put("viewingLabel", viewingLabel);

        Map<String, Object> top = new LinkedHashMap<>();
        top.put("data", buildTopPerformersSimple(studentScores, rosterById));
        data.put("topPerformers", top);

        Map<String, Object> atRisk = new LinkedHashMap<>();
        atRisk.put("data", buildAtRiskStudentsSimple(studentScores, missingIds, rosterById));
        data.put("atRiskStudents", atRisk);

        Map<String, Object> dist = new LinkedHashMap<>();
        dist.put("title", "Score Distribution");
        dist.put("xLabel", "Score Range");
        dist.put("yLabel", "Number of Students");
        dist.put("data", buildScoreDistributionSimple(studentScores.values()));
        data.put("scoreDistribution", dist);

        return data;
    }

    // ---- analytics: class-based ----

    private Map<String, Object> buildClassBasedData(String title, List<UUID> classroomIds,
                                                   LocalDate startDate, LocalDate endDate,
                                                   Instant start, Instant end,
                                                   List<UUID> selectedSubjectIds) {
        boolean singleClass = classroomIds != null && classroomIds.size() == 1;

        int overallTotalStudents = 0;
        int overallExpectedSubmissions = 0;
        int overallSubmissions = 0;
        int overallOnTime = 0;
        int overallLate = 0;
        int overallMissing = 0;
        double overallScoreSum = 0.0;
        int overallScoreCount = 0;

        List<Map<String, Object>> classroomsMeta = new ArrayList<>();
        List<Map<String, Object>> scoreAnalysisData = new ArrayList<>();
        List<Map<String, Object>> classComparisonData = new ArrayList<>();
        List<Map<String, Object>> submissionBreakdownDataMulti = new ArrayList<>();

        Map<UUID, Double> singleClassStudentAverages = new LinkedHashMap<>();
        Map<UUID, StudentScoreRow> singleClassLatestByStudent = new LinkedHashMap<>();
        Map<UUID, UserResponse> singleClassRoster = new HashMap<>();

        for (UUID classroomId : classroomIds) {
            Map<UUID, UserResponse> roster = fetchClassroomRoster(classroomId);
            int totalStudents = roster.size();
            if (singleClass) singleClassRoster = roster;

            List<AssessmentAssign> assigns = assessmentAssignRepository.findByClassroomId(classroomId);
            List<UUID> assessmentIds = assignedAssessmentIdsInRange(assigns, start, end, selectedSubjectIds);

            List<StudentScoreRow> classScores = new ArrayList<>();
            for (UUID assessmentId : assessmentIds) {
                List<StudentScoreRow> rows = submissionRepository
                        .findScoresByAssessmentIdInRange(assessmentId, start, end)
                        .stream()
                        .filter(row -> roster.containsKey(row.getUserId()))
                        .toList();
                classScores.addAll(rows);
            }

            Map<UUID, StudentScoreRow> latestByStudent = latestRowsByStudent(classScores);
            Map<StudentAssessmentKey, StudentScoreRow> latestByStudentAssessment = latestRowsByStudentAssessment(classScores);
            List<StudentScoreRow> countedScores = singleClass
                    ? new ArrayList<>(latestByStudent.values())
                    : new ArrayList<>(latestByStudentAssessment.values());

            int expectedSubmissions = singleClass ? totalStudents : totalStudents * assessmentIds.size();
            int submitted = countedScores.size();
            int late = (int) countedScores.stream().filter(r -> r.getStatus() == SubmissionStatus.LATE).count();
            int onTime = submitted - late;
            int missing = Math.max(0, expectedSubmissions - submitted);

            Map<UUID, Double> studentAverages = averageScoresByStudent(classScores);
            double scoreSum = studentAverages.values().stream()
                    .mapToDouble(Double::doubleValue)
                    .sum();
            int scoreCount = studentAverages.size();
            int avgScore = scoreCount == 0 ? 0 : (int) Math.round(scoreSum / scoreCount);
            int submissionRate = percentage(submitted, expectedSubmissions);

            if (singleClass) {
                singleClassLatestByStudent.putAll(latestByStudent);
                singleClassStudentAverages.putAll(studentAverages);
            }

            Classroom resolved = resolveClassroom(classroomId);
            String className = resolved != null && resolved.getClassName() != null
                    ? resolved.getClassName()
                    : "Classroom " + classroomId.toString().substring(0, 8);
            String classroomAbbre = resolved != null ? resolved.getClassroomAbbre() : null;

            Map<String, Object> meta = new LinkedHashMap<>();
            meta.put("classroomId", classroomId);
            meta.put("className", className);
            meta.put("classroomAbbre", classroomAbbre);
            meta.put("totalStudents", totalStudents);
            classroomsMeta.add(meta);

            Map<String, Object> sa = new LinkedHashMap<>();
            sa.put("classroomId", classroomId);
            sa.put("className", className);
            sa.put("classroomAbbre", classroomAbbre);
            sa.put("averageScore", avgScore);
            sa.put("submissionRate", submissionRate);
            scoreAnalysisData.add(sa);

            Map<String, Object> cc = new LinkedHashMap<>();
            cc.put("classroomId", classroomId);
            cc.put("className", className);
            cc.put("classroomAbbre", classroomAbbre);
            cc.put("totalStudents", totalStudents);
            cc.put("submitted", submitted);
            cc.put("submissionRate", submissionRate);
            cc.put("averageScore", avgScore);
            cc.put("onTime", onTime);
            cc.put("late", late);
            cc.put("missing", missing);
            classComparisonData.add(cc);

            int sbOnTime = percentage(onTime, expectedSubmissions);
            int sbLate = percentage(late, expectedSubmissions);
            int sbMissing = percentage(missing, expectedSubmissions);

            Map<String, Object> sbMulti = new LinkedHashMap<>();
            sbMulti.put("classroomId", classroomId);
            sbMulti.put("className", className);
            sbMulti.put("classroomAbbre", classroomAbbre);
            sbMulti.put("onTime", sbOnTime);
            sbMulti.put("late", sbLate);
            sbMulti.put("missing", sbMissing);
            submissionBreakdownDataMulti.add(sbMulti);

            overallTotalStudents += totalStudents;
            overallExpectedSubmissions += expectedSubmissions;
            overallSubmissions += submitted;
            overallOnTime += onTime;
            overallLate += late;
            overallMissing += missing;
            overallScoreSum += scoreSum;
            overallScoreCount += scoreCount;
        }

        if (singleClass) {
            Set<UUID> missingIds = new LinkedHashSet<>(singleClassRoster.keySet());
            missingIds.removeAll(singleClassLatestByStudent.keySet());

            Map<String, Object> summary = new LinkedHashMap<>();
            summary.put("totalStudents", overallTotalStudents);
            summary.put("totalSubmitted", overallSubmissions);
            summary.put("totalSubmissionRate", percentage(overallSubmissions, overallTotalStudents));
            summary.put("averageScore", overallScoreCount == 0 ? 0
                    : (int) Math.round(overallScoreSum / overallScoreCount));
            summary.put("onTime", overallOnTime);
            summary.put("late", overallLate);
            summary.put("missing", overallMissing);

            Map<String, Object> data = buildSingleClassBasedEnvelope(
                    title, startDate, endDate, summary,
                    singleClassroomBlock(classroomIds.get(0)),
                    singleClassStudentAverages, missingIds, singleClassLatestByStudent,
                    singleClassRoster, overallOnTime, overallLate, overallMissing);
            data.put("selectedSubjectIds", selectedSubjectIds);
            return data;
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalStudents", overallTotalStudents);
        summary.put("totalSubmissions", overallSubmissions);
        summary.put("submissionRate", percentage(overallSubmissions, overallExpectedSubmissions));
        summary.put("averageScore", overallScoreCount == 0 ? 0 : (int) Math.round(overallScoreSum / overallScoreCount));
        summary.put("onTime", overallOnTime);
        summary.put("late", overallLate);
        summary.put("missing", overallMissing);

        Map<String, Object> data = buildMultiClassEnvelope(title, startDate, endDate, classroomsMeta, summary,
                scoreAnalysisData, classComparisonData, submissionBreakdownDataMulti);
        data.put("selectedSubjectIds", selectedSubjectIds);
        return data;
    }

    private Map<String, Object> buildMultiClassEnvelope(String title,
                                                        LocalDate startDate,
                                                        LocalDate endDate,
                                                        List<Map<String, Object>> classroomsMeta,
                                                        Map<String, Object> summary,
                                                        List<Map<String, Object>> scoreAnalysisData,
                                                        List<Map<String, Object>> classComparisonData,
                                                        List<Map<String, Object>> submissionBreakdownDataMulti) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("viewMode", "MULTI_CLASS_COMPARISON");
        data.put("reportType", "CLASS_BASED");
        data.put("reportTitle", "Reports - " + title);
        data.put("viewingLabel", "All Classes Overview");
        data.put("description", "Overview of student performance and submission activity across the selected classes.");
        data.put("period", buildMultiClassPeriod(startDate, endDate));
        data.put("classrooms", classroomsMeta);
        data.put("summary", summary);

        Map<String, Object> scoreAnalysis = new LinkedHashMap<>();
        scoreAnalysis.put("title", "Score Analysis");
        scoreAnalysis.put("description", "Compares the average score percentage and submission rate for each selected class.");
        scoreAnalysis.put("xLabel", "Class");
        scoreAnalysis.put("yLabel", "Percentage");
        scoreAnalysis.put("legend", List.of(
                legendItem("averageScore", "Average Score"),
                legendItem("submissionRate", "Submission Rate")
        ));
        scoreAnalysis.put("data", scoreAnalysisData);
        data.put("scoreAnalysis", scoreAnalysis);

        Map<String, Object> classComparison = new LinkedHashMap<>();
        classComparison.put("title", "Class Comparison");
        classComparison.put("description", "Shows the completed submissions, submission rate, and average score for each class.");
        classComparison.put("data", classComparisonData);
        data.put("classComparison", classComparison);

        Map<String, Object> submissionBreakdown = new LinkedHashMap<>();
        submissionBreakdown.put("title", "Submission Breakdown by Class");
        submissionBreakdown.put("description", "Compares the percentage of on-time, late, and missing expected submissions in each selected class.");
        submissionBreakdown.put("xLabel", "Percentage");
        submissionBreakdown.put("yLabel", "Class");
        submissionBreakdown.put("legend", List.of(
                legendItem("onTime", "On-Time"),
                legendItem("late", "Late"),
                legendItem("missing", "Missing")
        ));
        submissionBreakdown.put("data", submissionBreakdownDataMulti);
        data.put("submissionBreakdownByClass", submissionBreakdown);

        return data;
    }

    private Map<String, Object> buildSingleClassBasedEnvelope(String title, LocalDate startDate, LocalDate endDate,
                                                              Map<String, Object> summary,
                                                              Map<String, Object> classroomBlock,
                                                              Map<UUID, Double> studentAverages,
                                                              Set<UUID> missingIds,
                                                              Map<UUID, StudentScoreRow> latestByStudent,
                                                              Map<UUID, UserResponse> rosterById,
                                                              int onTime,
                                                              int late,
                                                              int missing) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("reportType", "CLASS_BASED");
        data.put("reportTitle", title);
        data.put("viewingLabel", "Class Overview");
        data.put("period", buildPeriod(startDate, endDate));
        data.put("classroom", classroomBlock);
        data.put("summary", summary);
        data.put("submission", buildSubmissionBlock(onTime, late, missing));

        Map<String, Object> dist = new LinkedHashMap<>();
        dist.put("title", "Score Distribution");
        dist.put("xLabel", "Score Range");
        dist.put("yLabel", "Number of Graded Students");
        dist.put("scoreBasis", "GRADED_STUDENTS_ONLY");
        dist.put("data", buildScoreDistributionSimple(studentAverages.values()));
        data.put("scoreDistribution", dist);

        data.put("students", buildStudentsBlock(rosterById, studentAverages, missingIds, latestByStudent, classroomBlock));
        return data;
    }

    private Map<String, Object> buildSubmissionBlock(int onTime, int late, int missing) {
        Map<String, Object> submission = new LinkedHashMap<>();
        submission.put("title", "Submission");
        submission.put("onTime", onTime);
        submission.put("late", late);
        submission.put("missing", missing);
        return submission;
    }

    private Map<String, Object> legendItem(String key, String label) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("key", key);
        item.put("label", label);
        return item;
    }

    private Map<String, Object> buildStudentsBlock(Map<UUID, UserResponse> rosterById,
                                                   Map<UUID, Double> studentAverages,
                                                   Set<UUID> missingIds,
                                                   Map<UUID, StudentScoreRow> latestByStudent,
                                                   Map<String, Object> classroomBlock) {
        List<Map<String, Object>> students = rosterById.values().stream()
                .sorted(Comparator.comparing(this::studentName, String.CASE_INSENSITIVE_ORDER))
                .map(user -> buildStudentRow(user, studentAverages.get(user.getUserId()),
                        missingIds.contains(user.getUserId()), latestByStudent.get(user.getUserId()), classroomBlock))
                .toList();

        Map<String, Object> block = new LinkedHashMap<>();
        block.put("title", "Students in this Class");
        block.put("total", rosterById.size());
        block.put("data", students);
        return block;
    }

    private Map<String, Object> buildStudentRow(UserResponse user,
                                                Double averageScore,
                                                boolean missing,
                                                StudentScoreRow latestSubmission,
                                                Map<String, Object> classroomBlock) {
        String submissionStatus = submissionStatus(missing, latestSubmission);
        int roundedAverage = averageScore == null ? 0 : (int) Math.round(averageScore);

        Map<String, Object> row = new LinkedHashMap<>();
        row.put("studentId", user.getUserId());
        row.put("fullName", studentName(user));
        row.put("profileImage", user.getProfileImageUrl());
        row.put("className", classroomBlock.get("className"));
        row.put("classroomAbbre", classroomBlock.get("classroomAbbre"));
        row.put("gender", user.getGender());
        row.put("email", user.getEmail());
        row.put("dob", user.getBirthdate() == null ? null : user.getBirthdate().toString());
        row.put("averageScore", roundedAverage);
        row.put("submissionStatus", submissionStatus);
        row.put("status", studentPerformanceStatus(averageScore, submissionStatus));
        return row;
    }

    // ---- analytics helpers ----

    private List<UUID> assignedAssessmentIdsInRange(List<AssessmentAssign> assigns, Instant start, Instant end,
                                                    List<UUID> selectedSubjectIds) {
        Set<UUID> assessmentIds = new LinkedHashSet<>();
        Set<UUID> selectedSubjectIdSet = new LinkedHashSet<>(selectedSubjectIds);
        if (assigns == null) return new ArrayList<>();
        for (AssessmentAssign assign : assigns) {
            if (assign == null || assign.getAssessmentId() == null) continue;
            Assessment assessment = assessmentRepository.findById(assign.getAssessmentId());
            if (assessment != null
                    && assessmentOverlapsRange(assessment, start, end)
                    && isClassReportAssessmentIncluded(assessment, selectedSubjectIdSet)) {
                assessmentIds.add(assign.getAssessmentId());
            }
        }
        return new ArrayList<>(assessmentIds);
    }

    private boolean isClassReportAssessmentIncluded(Assessment assessment, Set<UUID> selectedSubjectIds) {
        if (assessment == null || selectedSubjectIds == null || selectedSubjectIds.isEmpty()) return false;
        UUID subjectId = assessment.getSubjectId();
        return subjectId != null && selectedSubjectIds.contains(subjectId);
    }

    private boolean assessmentOverlapsRange(Assessment assessment, Instant start, Instant end) {
        Instant assessmentStart = assessment.getStartAt();
        Instant assessmentEnd = assessment.getDueAt();
        if (assessmentStart == null && assessmentEnd == null) return true;
        if (assessmentStart == null) assessmentStart = assessmentEnd;
        if (assessmentEnd == null) assessmentEnd = assessmentStart;
        return !assessmentStart.isAfter(end) && !assessmentEnd.isBefore(start);
    }

    private Map<UUID, Double> averageScoresByStudent(Collection<StudentScoreRow> rows) {
        Map<UUID, List<Double>> scoresByStudent = new LinkedHashMap<>();
        latestRowsByStudentAssessment(rows).values().forEach(row -> {
            if (row.getScore() != null) {
                scoresByStudent
                        .computeIfAbsent(row.getUserId(), key -> new ArrayList<>())
                        .add(row.getScore().doubleValue());
            }
        });

        Map<UUID, Double> averages = new LinkedHashMap<>();
        scoresByStudent.forEach((userId, scores) ->
                averages.put(userId, scores.stream().mapToDouble(Double::doubleValue).average().orElse(0.0)));
        return averages;
    }

    private Map<UUID, StudentScoreRow> latestRowsByStudent(Collection<StudentScoreRow> rows) {
        Map<UUID, StudentScoreRow> latest = new LinkedHashMap<>();
        if (rows == null) return latest;
        for (StudentScoreRow row : rows) {
            if (row == null || row.getUserId() == null) continue;
            StudentScoreRow current = latest.get(row.getUserId());
            if (isLaterSubmission(row, current)) {
                latest.put(row.getUserId(), row);
            }
        }
        return latest;
    }

    private Map<StudentAssessmentKey, StudentScoreRow> latestRowsByStudentAssessment(Collection<StudentScoreRow> rows) {
        Map<StudentAssessmentKey, StudentScoreRow> latest = new LinkedHashMap<>();
        if (rows == null) return latest;
        for (StudentScoreRow row : rows) {
            if (row == null || row.getUserId() == null || row.getAssessmentId() == null) continue;
            StudentAssessmentKey key = new StudentAssessmentKey(row.getUserId(), row.getAssessmentId());
            StudentScoreRow current = latest.get(key);
            if (isLaterSubmission(row, current)) {
                latest.put(key, row);
            }
        }
        return latest;
    }

    private boolean isLaterSubmission(StudentScoreRow candidate, StudentScoreRow current) {
        if (current == null) return true;
        Instant candidateSubmittedAt = candidate.getSubmittedAt();
        Instant currentSubmittedAt = current.getSubmittedAt();
        if (candidateSubmittedAt != null && currentSubmittedAt == null) return true;
        if (candidateSubmittedAt == null && currentSubmittedAt != null) return false;
        if (candidateSubmittedAt != null) {
            int compared = candidateSubmittedAt.compareTo(currentSubmittedAt);
            if (compared != 0) return compared > 0;
        }
        if (candidate.getSubmissionId() == null || current.getSubmissionId() == null) {
            return candidate.getSubmissionId() != null;
        }
        return candidate.getSubmissionId().compareTo(current.getSubmissionId()) > 0;
    }

    private int percentage(int numerator, int denominator) {
        if (denominator <= 0) return 0;
        int value = (int) Math.round(100.0 * numerator / denominator);
        return Math.max(0, Math.min(100, value));
    }

    private Map<String, Object> buildMultiClassPeriod(LocalDate startDate, LocalDate endDate) {
        String startMonth = startDate.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        String endMonth = endDate.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        Map<String, Object> period = new LinkedHashMap<>();
        period.put("year", startDate.getYear());
        period.put("month", startMonth.equals(endMonth) ? startMonth : startMonth + " - " + endMonth);
        period.put("startDate", startDate.toString());
        period.put("endDate", endDate.toString());
        return period;
    }

    private String submissionStatus(boolean missing, StudentScoreRow latestSubmission) {
        if (missing || latestSubmission == null) return "MISSING";
        return latestSubmission.getStatus() == SubmissionStatus.LATE ? "LATE" : "SUBMITTED";
    }

    private String studentPerformanceStatus(Double averageScore, String submissionStatus) {
        if ("MISSING".equals(submissionStatus)) return "AT_RISK";
        if (averageScore == null) return "ON_TRACK";
        if (averageScore <= AT_RISK_THRESHOLD) return "AT_RISK";
        if (averageScore >= 80) return "EXCELLENT";
        return "ON_TRACK";
    }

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
                                    .fullName(u.getFullName())
                                    .email(u.getEmail())
                                    .gender(u.getGender() == null ? null : u.getGender().name())
                                    .birthdate(u.getBirthdate())
                                    .profileImageUrl(u.getProfileImage())
                                    .build(),
                            (a, b) -> a));
        } catch (Exception e) {
            return new HashMap<>();
        }
    }

    private List<Map<String, Object>> buildTopPerformersSimple(Map<UUID, Double> studentScores,
                                                               Map<UUID, UserResponse> rosterById) {
        List<Map.Entry<UUID, Double>> sorted = studentScores.entrySet().stream()
                .sorted(Map.Entry.<UUID, Double>comparingByValue().reversed())
                .limit(TOP_PERFORMERS_LIMIT)
                .toList();
        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 0; i < sorted.size(); i++) {
            Map.Entry<UUID, Double> e = sorted.get(i);
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("rank", i + 1);
            entry.put("score", (int) Math.round(e.getValue()));
            entry.put("studentName", studentName(rosterById.get(e.getKey())));
            result.add(entry);
        }
        return result;
    }

    private List<Map<String, Object>> buildAtRiskStudentsSimple(Map<UUID, Double> studentScores,
                                                                Set<UUID> missingIds,
                                                                Map<UUID, UserResponse> rosterById) {
        List<Map<String, Object>> result = new ArrayList<>();
        studentScores.entrySet().stream()
                .filter(e -> e.getValue() <= AT_RISK_THRESHOLD)
                .sorted(Map.Entry.comparingByValue())
                .limit(AT_RISK_LIMIT)
                .forEach(e -> {
                    int score = (int) Math.round(e.getValue());
                    Map<String, Object> entry = new LinkedHashMap<>();
                    entry.put("score", score);
                    entry.put("riskLevel", score < 50 ? "HIGH" : "MEDIUM");
                    entry.put("studentName", studentName(rosterById.get(e.getKey())));
                    result.add(entry);
                });
        for (UUID missingId : missingIds) {
            if (result.size() >= AT_RISK_LIMIT) break;
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("status", "MISSING");
            entry.put("riskLevel", "HIGH");
            entry.put("studentName", studentName(rosterById.get(missingId)));
            result.add(entry);
        }
        return result;
    }

    private List<Map<String, Object>> buildScoreDistributionSimple(Collection<Double> scores) {
        int b81 = 0, b61 = 0, b41 = 0, b21 = 0, b0 = 0;
        for (Double s : scores) {
            if (s == null) continue;
            int v = (int) Math.round(s);
            if (v >= 81) b81++;
            else if (v >= 61) b61++;
            else if (v >= 41) b41++;
            else if (v >= 21) b21++;
            else b0++;
        }
        List<Map<String, Object>> data = new ArrayList<>();
        data.add(distRow("0\u201320%", b0));
        data.add(distRow("21\u201340%", b21));
        data.add(distRow("41\u201360%", b41));
        data.add(distRow("61\u201380%", b61));
        data.add(distRow("81\u2013100%", b81));
        return data;
    }

    private Map<String, Object> distRow(String range, int count) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("count", count);
        row.put("range", range);
        return row;
    }

    private String studentName(UserResponse user) {
        if (user == null) return "";
        if (user.getFullName() != null && !user.getFullName().isBlank()) {
            return user.getFullName().trim();
        }
        String first = Objects.toString(user.getFirstName(), "");
        String last = Objects.toString(user.getLastName(), "");
        return (first + " " + last).trim();
    }

    private record StudentAssessmentKey(UUID userId, UUID assessmentId) {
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
                .selectedSubjectIds(selectedSubjectIdsForResponse(report))
                .reportData(parsedReportData)
                .build();
    }

    private List<UUID> selectedSubjectIdsForResponse(Report report) {
        if (report == null || report.getReportType() != ReportType.CLASS) {
            return null;
        }
        List<UUID> subjectIds = readSelectedSubjectIds(report.getReportData());
        return subjectIds.isEmpty() ? null : subjectIds;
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
