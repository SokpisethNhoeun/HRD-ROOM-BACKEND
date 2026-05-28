package org.hrdroom.hrdroombackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.ReportType;
import org.hrdroom.hrdroombackend.model.request.ClassBasedReportRequest;
import org.hrdroom.hrdroombackend.model.request.ReportUpdateRequest;
import org.hrdroom.hrdroombackend.model.request.TaskBasedReportRequest;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.model.response.ReportCreateResponse;
import org.hrdroom.hrdroombackend.model.response.ReportDetailResponse;
import org.hrdroom.hrdroombackend.model.response.ReportListResponse;
import org.hrdroom.hrdroombackend.model.response.ReportSummaryResponse;
import org.hrdroom.hrdroombackend.service.ReportService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reports")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAuthority('teacher')")
@RequiredArgsConstructor
@Tag(name = "Report Management", description = "Endpoints for generating, viewing, and managing teacher reports")
public class ReportController {

    private final ReportService reportService;

    @PreAuthorize("hasAuthority('admin')")
    @GetMapping
    @Operation(summary = "List reports with summary")
    public ApiResponse<ReportListResponse> getReports(
            @RequestParam(required = false, defaultValue = "ALL") ReportType type,
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "10") int size
    ) {
        ReportListResponse response = reportService.getReports(type, page, size);
        return ApiResponse.success("Reports retrieved successfully", response);
    }



    @GetMapping("/my")
    @Operation(summary = "get my List reports with summary")
    public ApiResponse<ReportListResponse> getMyReports(
            @RequestParam(required = false, defaultValue = "ALL") ReportType type,
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "10") int size
    ) {
        ReportListResponse response = reportService.getMyReports(type, page, size);
        return ApiResponse.success("Reports retrieved successfully", response);
    }


    @GetMapping("/{reportId}")
    @Operation(summary = "Get report detail with full report data")
    public ApiResponse<ReportDetailResponse> getReportById(@PathVariable UUID reportId) {
        ReportDetailResponse response = reportService.getReportById(reportId);
        return ApiResponse.success("Report retrieved successfully", response);
    }

    @PostMapping("/class-based")
    @Operation(summary = "Generate a class-based report")
    public ApiResponse<ReportCreateResponse> createClassBasedReport(@Valid @RequestBody ClassBasedReportRequest request) {
        ReportCreateResponse response = reportService.generateClassBasedReport(request);
        return ApiResponse.success(response.getMessage(), response, HttpStatus.CREATED);
    }

    @PostMapping("/task-based")
    @Operation(summary = "Generate a task-based report")
    public ApiResponse<ReportCreateResponse> createTaskBasedReport(@Valid @RequestBody TaskBasedReportRequest request) {
        ReportCreateResponse response = reportService.generateTaskBasedReport(request);
        return ApiResponse.success(response.getMessage(), response, HttpStatus.CREATED);
    }

    @PutMapping("/{reportId}")
    @Operation(summary = "Update report metadata (title only)")
    public ApiResponse<ReportCreateResponse> updateReport(@PathVariable UUID reportId,
                                                         @Valid @RequestBody ReportUpdateRequest request) {
        ReportCreateResponse response = reportService.updateReport(reportId, request);
        return ApiResponse.success(response.getMessage(), response);
    }

    @PutMapping("/{reportId}/regenerate")
    @Operation(summary = "Regenerate report data from current submissions and grades")
    public ApiResponse<ReportCreateResponse> regenerateReport(@PathVariable UUID reportId,
                                                             @RequestBody(required = false) Map<String, Object> body) {
        ReportCreateResponse response = reportService.regenerateReport(reportId);
        return ApiResponse.success(response.getMessage(), response);
    }

    @DeleteMapping("/{reportId}")
    @Operation(summary = "Soft delete a report")
    public ApiResponse<Map<String, Object>> deleteReport(@PathVariable UUID reportId) {
        reportService.deleteReport(reportId);
        Map<String, Object> payload = Map.of(
                "message", "Report deleted successfully",
                "reportId", reportId
        );
        return ApiResponse.success("Report deleted successfully", payload);
    }

    // ============================================================
    // /my panel split endpoints
    // ============================================================

    @GetMapping("/my/summary")
    @Operation(summary = "Get the my-reports summary panel")
    public ApiResponse<ReportSummaryResponse> getMyReportsSummary() {
        return ApiResponse.success(
                "My reports summary retrieved successfully",
                reportService.getMyReportsSummary()
        );
    }

    @GetMapping("/my/list")
    @Operation(summary = "Get the my-reports list panel (paginated, no summary)")
    public ApiResponse<ReportListResponse> getMyReportsList(
            @RequestParam(required = false, defaultValue = "ALL") ReportType type,
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "10") int size
    ) {
        return ApiResponse.success(
                "My reports list retrieved successfully",
                reportService.getMyReportsList(type, page, size)
        );
    }

    // ============================================================
    // /{reportId} panel split endpoints
    // ============================================================

    @GetMapping("/{reportId}/meta")
    @Operation(summary = "Get report metadata (top-level fields, no reportData)")
    public ApiResponse<ReportDetailResponse> getReportMeta(@PathVariable UUID reportId) {
        return ApiResponse.success(
                "Report metadata retrieved successfully",
                reportService.getReportMeta(reportId)
        );
    }

    @GetMapping("/{reportId}/summary")
    @Operation(summary = "Get report summary panel")
    public ApiResponse<Object> getReportSummary(@PathVariable UUID reportId) {
        return ApiResponse.success(
                "Report summary retrieved successfully",
                reportService.getReportSummary(reportId)
        );
    }

    @GetMapping("/{reportId}/top-performers")
    @Operation(summary = "Get report top performers panel")
    public ApiResponse<Object> getReportTopPerformers(@PathVariable UUID reportId) {
        return ApiResponse.success(
                "Report top performers retrieved successfully",
                reportService.getReportTopPerformers(reportId)
        );
    }

    @GetMapping("/{reportId}/at-risk-students")
    @Operation(summary = "Get report at-risk students panel")
    public ApiResponse<Object> getReportAtRiskStudents(@PathVariable UUID reportId) {
        return ApiResponse.success(
                "Report at-risk students retrieved successfully",
                reportService.getReportAtRiskStudents(reportId)
        );
    }

    @GetMapping("/{reportId}/score-distribution")
    @Operation(summary = "Get report score distribution panel")
    public ApiResponse<Object> getReportScoreDistribution(@PathVariable UUID reportId) {
        return ApiResponse.success(
                "Report score distribution retrieved successfully",
                reportService.getReportScoreDistribution(reportId)
        );
    }

    @GetMapping("/{reportId}/score-analysis")
    @Operation(summary = "Get report score analysis panel (multi-class reports)")
    public ApiResponse<Object> getReportScoreAnalysis(@PathVariable UUID reportId) {
        return ApiResponse.success(
                "Report score analysis retrieved successfully",
                reportService.getReportScoreAnalysis(reportId)
        );
    }

    @GetMapping("/{reportId}/class-comparison")
    @Operation(summary = "Get report class comparison panel (multi-class reports)")
    public ApiResponse<Object> getReportClassComparison(@PathVariable UUID reportId) {
        return ApiResponse.success(
                "Report class comparison retrieved successfully",
                reportService.getReportClassComparison(reportId)
        );
    }

    @GetMapping("/{reportId}/submission-breakdown-by-class")
    @Operation(summary = "Get report submission breakdown by class panel (multi-class reports)")
    public ApiResponse<Object> getReportSubmissionBreakdownByClass(@PathVariable UUID reportId) {
        return ApiResponse.success(
                "Report submission breakdown by class retrieved successfully",
                reportService.getReportSubmissionBreakdownByClass(reportId)
        );
    }
}
