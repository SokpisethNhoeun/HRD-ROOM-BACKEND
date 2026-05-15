package org.hrdroom.hrdroombackend.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.AssessmentStatus;
import org.hrdroom.hrdroombackend.model.enumeration.AssessmentType;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssessmentResponse {
    private UUID assessmentId;
    private String title;
    private AssessmentStatus status;
    private AssessmentType assessmentType;
    private Instant dueAt;
    private String subjectName; // From JOIN
    private String creatorName; // From JOIN (User)
}