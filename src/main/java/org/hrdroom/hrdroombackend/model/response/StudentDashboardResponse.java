package org.hrdroom.hrdroombackend.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StudentDashboardResponse {
    private Student student;
    private Summary summary;
    private ScoreTrendOverTasks scoreTrendOverTasks;
    private SubmissionTrendsDonut submissionTrendsDonut;
    private WeeklyVsRequiredProgress weeklyVsRequiredProgress;
    private List<ActivityLogResponse> activityLogs;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Student {
        private UUID studentId;
        private String studentName;
        private String email;
        private String profileImageUrl;
        private UUID classroomId;
        private String className;
        private String classroomAbbre;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Summary {
        private TaskAssigned taskAssigned;
        private TaskCompleted taskCompleted;
        private TotalHoursLogged totalHoursLogged;
        private OnTimeRate onTimeRate;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class TaskAssigned {
        private Integer value;
        private Integer activeNow;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class TaskCompleted {
        private Integer value;
        private Integer completionRate;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class TotalHoursLogged {
        private Double value;
        private Double thisMonthHours;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class OnTimeRate {
        private Integer value;
        private Integer submittedCount;
        private Integer totalSubmissionCount;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ScoreTrendOverTasks {
        private String title;
        private String description;
        private String xLabel;
        private String yLabel;
        private List<LegendItemResponse> legend;
        private List<ScoreTrendPoint> data;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ScoreTrendPoint {
        private UUID taskId;
        private String taskLabel;
        private Integer yourScore;
        private Integer classAverageScore;
        private Integer classRequired;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class SubmissionTrendsDonut {
        private String title;
        private Double centerValue;
        private String centerLabel;
        private List<SubmissionTrendSegment> data;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class SubmissionTrendSegment {
        private String status;
        private String label;
        private Integer count;
        private Double percentage;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class WeeklyVsRequiredProgress {
        private String title;
        private String xLabel;
        private String yLabel;
        private List<LegendItemResponse> legend;
        private List<WeeklyVsRequiredPoint> data;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class WeeklyVsRequiredPoint {
        private String week;
        private Double loggedHours;
        private Double requiredHours;
    }
}
