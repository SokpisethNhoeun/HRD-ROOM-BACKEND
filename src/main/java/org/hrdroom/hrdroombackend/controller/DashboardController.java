package org.hrdroom.hrdroombackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.model.response.StudentDashboardResponse;
import org.hrdroom.hrdroombackend.model.response.TeacherDashboardResponse;
import org.hrdroom.hrdroombackend.service.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
