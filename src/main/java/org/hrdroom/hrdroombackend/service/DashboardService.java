package org.hrdroom.hrdroombackend.service;

import org.hrdroom.hrdroombackend.model.response.StudentDashboardResponse;
import org.hrdroom.hrdroombackend.model.response.TeacherDashboardResponse;

public interface DashboardService {
    TeacherDashboardResponse getTeacherDashboard();
    StudentDashboardResponse getStudentDashboard();
}
