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
import org.hrdroom.hrdroombackend.model.response.SubmissionDonutResponse;
import org.hrdroom.hrdroombackend.model.response.SubmissionTrendResponse;
import org.hrdroom.hrdroombackend.model.response.WeeklyVsRequiredResponse;
import org.hrdroom.hrdroombackend.service.DashboardService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/dashboard")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Aggregated dashboard data with role-based logic")
public class DashboardController {

    private final DashboardService dashboardService;
    private final UserAuthenticated userAuthenticated;

    @GetMapping
    @Operation(summary = "Get the authenticated user's dashboard (Teacher or Student)")
    public ApiResponse<Object> getDashboard() {
        String role = userAuthenticated.getCurrentUser().getRole();
        String message = "teacher".equalsIgnoreCase(role)
                ? "Teacher dashboard retrieved successfully"
                : "Dashboard retrieved successfully";
        return ApiResponse.success(
                message,
                dashboardService.getDashboard()
        );
    }

    @GetMapping("/summary")
    @Operation(summary = "Get the dashboard summary panel")
    public ApiResponse<Object> getSummary() {
        return ApiResponse.success(
                "Summary retrieved successfully",
                dashboardService.getSummary()
        );
    }

    @GetMapping("/submission-trend")
    @Operation(summary = "Get the weekly submission trend panel")
    public ApiResponse<SubmissionTrendResponse> getSubmissionTrend() {
        return ApiResponse.success(
                "Submission trend retrieved successfully",
                dashboardService.getSubmissionTrend()
        );
    }

    // ============================================================
    // Teacher-specific panels (Now under root /dashboard)
    // ============================================================

    @GetMapping("/recent-tasks")
    @PreAuthorize("hasAuthority('teacher')")
    @Operation(summary = "Get the teacher recent tasks panel")
    public ApiResponse<List<RecentTaskResponse>> getTeacherRecentTasks() {
        return ApiResponse.success(
                "Recent tasks retrieved successfully",
                dashboardService.getTeacherRecentTasks()
        );
    }

    @GetMapping("/student-progress")
    @PreAuthorize("hasAuthority('teacher')")
    @Operation(summary = "Get the teacher at-risk student progress panel")
    public ApiResponse<List<StudentProgressResponse>> getTeacherStudentProgress() {
        return ApiResponse.success(
                "Student progress retrieved successfully",
                dashboardService.getTeacherStudentProgress()
        );
    }

    @GetMapping("/current-tasks")
    @PreAuthorize("hasAuthority('teacher')")
    @Operation(summary = "Get the teacher current tasks panel")
    public ApiResponse<List<CurrentTaskResponse>> getTeacherCurrentTasks() {
        return ApiResponse.success(
                "Current tasks retrieved successfully",
                dashboardService.getTeacherCurrentTasks()
        );
    }

    @GetMapping("/reminder")
    @PreAuthorize("hasAuthority('teacher')")
    @Operation(summary = "Get the teacher meeting reminder panel")
    public ApiResponse<ReminderResponse> getTeacherReminder() {
        return ApiResponse.success(
                "Reminder retrieved successfully",
                dashboardService.getTeacherReminder()
        );
    }

    // ============================================================
    // Student-specific panels (Now under root /dashboard)
    // ============================================================

    @GetMapping("/student")
    @PreAuthorize("hasAuthority('student')")
    @Operation(summary = "Get the student dashboard")
    public ApiResponse<StudentDashboardResponse> getStudentDashboard() {
        return ApiResponse.success(
                "Student dashboard retrieved successfully",
                dashboardService.getStudentDashboard()
        );
    }

    @GetMapping("/info")
    @PreAuthorize("hasAuthority('student')")
    @Operation(summary = "Get the student info panel")
    public ApiResponse<StudentInfoResponse> getStudentInfo() {
        return ApiResponse.success(
                "Student info retrieved successfully",
                dashboardService.getStudentInfo()
        );
    }

    @GetMapping("/submission-trends-donut")
    @PreAuthorize("hasAuthority('student')")
    @Operation(summary = "Get the student submission trends donut panel")
    public ApiResponse<SubmissionDonutResponse> getStudentSubmissionTrendsDonut() {
        return ApiResponse.success(
                "Submission trends donut retrieved successfully",
                dashboardService.getStudentSubmissionTrendsDonut()
        );
    }

    @GetMapping("/weekly-vs-required-progress")
    @PreAuthorize("hasAuthority('student')")
    @Operation(summary = "Get the student weekly vs required progress panel")
    public ApiResponse<WeeklyVsRequiredResponse> getStudentWeeklyVsRequiredProgress() {
        return ApiResponse.success(
                "Weekly vs required progress retrieved successfully",
                dashboardService.getStudentWeeklyVsRequiredProgress()
        );
    }

    @GetMapping("/activity-logs")
    @PreAuthorize("hasAuthority('student')")
    @Operation(summary = "Get the student activity logs panel")
    public ApiResponse<List<ActivityLogResponse>> getStudentActivityLogs() {
        return ApiResponse.success(
                "Activity logs retrieved successfully",
                dashboardService.getStudentActivityLogs()
        );
    }
}
