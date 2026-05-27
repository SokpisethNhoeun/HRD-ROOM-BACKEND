package org.hrdroom.hrdroombackend.service;

import org.hrdroom.hrdroombackend.model.response.ActivityLogResponse;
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
import org.hrdroom.hrdroombackend.model.response.TeacherSuggestionStatsResponse;
import org.hrdroom.hrdroombackend.model.response.TeacherSummaryResponse;
import org.hrdroom.hrdroombackend.model.response.WeeklyVsRequiredResponse;

import java.util.List;

public interface DashboardService {
    Object getDashboard();
    Object getSummary();
    SubmissionTrendResponse getSubmissionTrend();
    TeacherDashboardResponse getTeacherDashboard();
    StudentDashboardResponse getStudentDashboard();
    TeacherSummaryResponse getTeacherSummary();
    SubmissionTrendResponse getTeacherSubmissionTrend();
    List<RecentTaskResponse> getTeacherRecentTasks();
    List<StudentProgressResponse> getTeacherStudentProgress();
    List<CurrentTaskResponse> getTeacherCurrentTasks();
    ReminderResponse getTeacherReminder();
    TeacherSuggestionStatsResponse getTeacherSuggestionStats();
    StudentInfoResponse getStudentInfo();
    StudentSummaryResponse getStudentSummary();
    SubmissionDonutResponse getStudentSubmissionTrendsDonut();
    SubmissionTrendResponse getStudentSubmissionTrend();
    WeeklyVsRequiredResponse getStudentWeeklyVsRequiredProgress();
    List<ActivityLogResponse> getStudentActivityLogs();
}
