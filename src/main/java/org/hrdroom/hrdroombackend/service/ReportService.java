package org.hrdroom.hrdroombackend.service;

import org.hrdroom.hrdroombackend.model.enumeration.ReportType;
import org.hrdroom.hrdroombackend.model.request.ClassBasedReportRequest;
import org.hrdroom.hrdroombackend.model.request.ReportUpdateRequest;
import org.hrdroom.hrdroombackend.model.request.TaskBasedReportRequest;
import org.hrdroom.hrdroombackend.model.response.ReportCreateResponse;
import org.hrdroom.hrdroombackend.model.response.ReportDetailResponse;
import org.hrdroom.hrdroombackend.model.response.ReportListResponse;
import org.hrdroom.hrdroombackend.model.response.ReportSummaryResponse;

import java.util.UUID;

public interface ReportService {

    ReportCreateResponse generateClassBasedReport(ClassBasedReportRequest request);

    ReportCreateResponse generateTaskBasedReport(TaskBasedReportRequest request);

    ReportListResponse getReports(ReportType type, int page, int size);

    ReportDetailResponse getReportById(UUID reportId);

    ReportCreateResponse updateReport(UUID reportId, ReportUpdateRequest request);

    ReportCreateResponse regenerateReport(UUID reportId);

    void deleteReport(UUID reportId);

    ReportListResponse getMyReports(ReportType type, int page, int size);

    ReportSummaryResponse getMyReportsSummary();

    ReportListResponse getMyReportsList(ReportType type, int page, int size);

    ReportDetailResponse getReportMeta(UUID reportId);

    Object getReportSummary(UUID reportId);

    Object getReportTopPerformers(UUID reportId);

    Object getReportAtRiskStudents(UUID reportId);

    Object getReportScoreDistribution(UUID reportId);

    Object getReportScoreAnalysis(UUID reportId);

    Object getReportClassComparison(UUID reportId);

    Object getReportSubmissionBreakdownByClass(UUID reportId);
}
