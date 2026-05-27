package org.hrdroom.hrdroombackend.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TeacherDashboardResponse {
    private TeacherDashboardSummaryResponse summary;
    private SubmissionTrendResponse submissionTrend;
    private List<RecentTaskResponse> recentTasks;
    private List<StudentProgressResponse> studentProgress;
    private List<CurrentTaskResponse> currentTasks;
    private ReminderResponse reminder;
}
