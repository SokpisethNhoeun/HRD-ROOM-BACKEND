package org.hrdroom.hrdroombackend.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WeeklyVsRequiredPointResponse {
    private UUID classroomId;
    private String className;
    private String classroomAbbre;
    private Integer averageScore;
    private Integer requiredProgress;
    private Integer submissionBreakdown;
}
