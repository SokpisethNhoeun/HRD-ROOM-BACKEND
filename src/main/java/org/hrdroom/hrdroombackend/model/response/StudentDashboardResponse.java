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
public class StudentDashboardResponse {
    private StudentInfoResponse student;
    private StudentSummaryResponse summary;
    private SubmissionDonutResponse submissionTrendsDonut;
    private SubmissionTrendResponse submissionTrend;
    private WeeklyVsRequiredResponse weeklyVsRequiredProgress;
    private List<ActivityLogResponse> activityLogs;
}
