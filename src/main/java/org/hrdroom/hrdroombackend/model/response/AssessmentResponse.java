package org.hrdroom.hrdroombackend.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.model.entity.AssessmentAssign;
import org.hrdroom.hrdroombackend.model.entity.Subject;
import org.hrdroom.hrdroombackend.model.entity.User;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AssessmentResponse {
    private UUID assessmentId;
    private String title;
    private String status;
    private String assessmentType;
    private Instant dueAt;
    private Instant startAt;
    private Integer requiredDailyMinutes;
    private Integer maxScore;
    private User assignedBy;
    private SubjectResponse subject;
    private AssessmentAssign studentWorks;
}