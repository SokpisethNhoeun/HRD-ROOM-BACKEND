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
}
