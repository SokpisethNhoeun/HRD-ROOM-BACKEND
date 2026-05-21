package org.hrdroom.hrdroombackend.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TeacherSummaryResponse {
    private Integer totalTasks;
    private Integer totalSubmissionRate;
    private Integer lateSubmissionRate;
    private Integer atRiskStudents;
}
