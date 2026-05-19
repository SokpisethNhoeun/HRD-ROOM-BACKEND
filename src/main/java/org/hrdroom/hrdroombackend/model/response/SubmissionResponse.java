package org.hrdroom.hrdroombackend.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.model.entity.SubmissionResource;
import org.hrdroom.hrdroombackend.model.enumeration.SubmissionStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmissionResponse {
    private UUID submissionId;
    private SubmissionStatus status;
    private Instant submittedAt;
    private String studentName;
    private String assessmentTitle;
    private Boolean isResubmission;
    private List<SubmissionResource> submissionResources;
    private GradeResponse grade;
}
