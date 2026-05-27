package org.hrdroom.hrdroombackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.model.response.ActivityLogResponse;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.model.response.CurrentTaskResponse;
import org.hrdroom.hrdroombackend.model.response.RecentTaskResponse;
import org.hrdroom.hrdroombackend.model.response.ReminderResponse;
import org.hrdroom.hrdroombackend.model.response.StudentDashboardResponse;
import org.hrdroom.hrdroombackend.model.response.StudentInfoResponse;
import org.hrdroom.hrdroombackend.model.response.StudentProgressResponse;
import org.hrdroom.hrdroombackend.model.response.StudentSummaryResponse;
import org.hrdroom.hrdroombackend.model.response.SubmissionDonutResponse;
import org.hrdroom.hrdroombackend.model.response.SubmissionTrendResponse;
import org.hrdroom.hrdroombackend.model.response.TeacherDashboardResponse;
import org.hrdroom.hrdroombackend.model.response.TeacherSummaryResponse;
import org.hrdroom.hrdroombackend.model.response.WeeklyVsRequiredResponse;
import org.hrdroom.hrdroombackend.service.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/dashboard")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Teacher and student dashboard aggregates")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/teacher")
    @PreAuthorize("hasAuthority('teacher')")
    @Operation(summary = "Get the authenticated teacher's dashboard")
    public ApiResponse<TeacherDashboardResponse> getTeacherDashboard() {
        return ApiResponse.success(
                "Teacher dashboard retrieved successfully",
                dashboardService.getTeacherDashboard()
        );
    }

    @GetMapping("/student")
    @PreAuthorize("hasAuthority('student')")
    @Operation(summary = "Get the authenticated student's dashboard")
    public ApiResponse<StudentDashboardResponse> getStudentDashboard() {
        return ApiResponse.success(
                "Student dashboard retrieved successfully",
                dashboardService.getStudentDashboard()
        );
    }

    // ============================================================
    // Teacher dashboard panels (split endpoints)
    // ============================================================

    @GetMapping("/teacher/summary")
    @PreAuthorize("hasAuthority('teacher')")
    @Operation(summary = "Get the teacher dashboard summary panel")
    public ApiResponse<TeacherSummaryResponse> getTeacherSummary() {
        return ApiResponse.success(
                "Teacher summary retrieved successfully",
                dashboardService.getTeacherSummary()
        );
    }

    @GetMapping("/teacher/submission-trend")
    @PreAuthorize("hasAuthority('teacher')")
    @Operation(summary = "Get the teacher weekly submission trend panel")
    public ApiResponse<SubmissionTrendResponse> getTeacherSubmissionTrend() {
        return ApiResponse.success(
                "Teacher submission trend retrieved successfully",
                dashboardService.getTeacherSubmissionTrend()
        );
    }

    @GetMapping("/teacher/recent-tasks")
    @PreAuthorize("hasAuthority('teacher')")
    @Operation(summary = "Get the teacher recent tasks panel")
    public ApiResponse<List<RecentTaskResponse>> getTeacherRecentTasks() {
        return ApiResponse.success(
                "Teacher recent tasks retrieved successfully",
                dashboardService.getTeacherRecentTasks()
        );
    }

    @GetMapping("/teacher/student-progress")
    @PreAuthorize("hasAuthority('teacher')")
    @Operation(summary = "Get the teacher at-risk student progress panel")
    public ApiResponse<List<StudentProgressResponse>> getTeacherStudentProgress() {
        return ApiResponse.success(
                "Teacher student progress retrieved successfully",
                dashboardService.getTeacherStudentProgress()
        );
    }

    @GetMapping("/teacher/current-tasks")
    @PreAuthorize("hasAuthority('teacher')")
    @Operation(summary = "Get the teacher current tasks panel")
    public ApiResponse<List<CurrentTaskResponse>> getTeacherCurrentTasks() {
        return ApiResponse.success(
                "Teacher current tasks retrieved successfully",
                dashboardService.getTeacherCurrentTasks()
        );
    }

    @GetMapping("/teacher/reminder")
    @PreAuthorize("hasAuthority('teacher')")
    @Operation(summary = "Get the teacher meeting reminder panel")
    public ApiResponse<ReminderResponse> getTeacherReminder() {
        return ApiResponse.success(
                "Teacher reminder retrieved successfully",
                dashboardService.getTeacherReminder()
        );
    }

    // ============================================================
    // Student dashboard panels (split endpoints)
    // ============================================================

    @GetMapping("/student/info")
    @PreAuthorize("hasAuthority('student')")
    @Operation(summary = "Get the student info panel")
    public ApiResponse<StudentInfoResponse> getStudentInfo() {
        return ApiResponse.success(
                "Student info retrieved successfully",
                dashboardService.getStudentInfo()
        );
    }

    @GetMapping("/student/summary")
    @PreAuthorize("hasAuthority('student')")
    @Operation(summary = "Get the student summary panel")
    public ApiResponse<StudentSummaryResponse> getStudentSummary() {
        return ApiResponse.success(
                "Student summary retrieved successfully",
                dashboardService.getStudentSummary()
        );
    }

    @GetMapping("/student/submission-trends-donut")
    @PreAuthorize("hasAuthority('student')")
    @Operation(summary = "Get the student submission trends donut panel")
    public ApiResponse<SubmissionDonutResponse> getStudentSubmissionTrendsDonut() {
        return ApiResponse.success(
                "Student submission trends donut retrieved successfully",
                dashboardService.getStudentSubmissionTrendsDonut()
        );
    }

    @GetMapping("/student/submission-trend")
    @PreAuthorize("hasAuthority('student')")
    @Operation(summary = "Get the student weekly submission trend panel")
    public ApiResponse<SubmissionTrendResponse> getStudentSubmissionTrend() {
        return ApiResponse.success(
                "Student submission trend retrieved successfully",
                dashboardService.getStudentSubmissionTrend()
        );
    }

    @GetMapping("/student/weekly-vs-required-progress")
    @PreAuthorize("hasAuthority('student')")
    @Operation(summary = "Get the student weekly vs required progress panel")
    public ApiResponse<WeeklyVsRequiredResponse> getStudentWeeklyVsRequiredProgress() {
        return ApiResponse.success(
                "Student weekly vs required progress retrieved successfully",
                dashboardService.getStudentWeeklyVsRequiredProgress()
        );
    }

    @GetMapping("/student/activity-logs")
    @PreAuthorize("hasAuthority('student')")
    @Operation(summary = "Get the student activity logs panel")
    public ApiResponse<List<ActivityLogResponse>> getStudentActivityLogs() {
        return ApiResponse.success(
                "Student activity logs retrieved successfully",
                dashboardService.getStudentActivityLogs()
        );
    }
}
