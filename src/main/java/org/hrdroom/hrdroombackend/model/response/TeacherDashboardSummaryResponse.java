package org.hrdroom.hrdroombackend.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TeacherDashboardSummaryResponse {
    private TotalTasks totalTasks;
    private ValueMetric activeTasks;
    private RateMetric submissionRate;
    private RateMetric lateSubmissionRate;
    private ValueMetric atRiskStudents;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class TotalTasks {
        private Integer value;
        private Integer totalClasses;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ValueMetric {
        private Integer value;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class RateMetric {
        private Double value;
        private Double change;
        private String changeDirection;
        private String comparisonLabel;
    }
}
