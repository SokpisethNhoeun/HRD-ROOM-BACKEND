package org.hrdroom.hrdroombackend.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.SubmissionStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentScoreRow {
    private UUID userId;
    private UUID assessmentId;
    private UUID submissionId;
    private SubmissionStatus status;
    private Instant submittedAt;
    private BigDecimal score;
}
