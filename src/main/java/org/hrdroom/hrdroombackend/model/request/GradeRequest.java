package org.hrdroom.hrdroombackend.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GradeRequest {
    private UUID submissionId;
    private Double score;
    private String feedback;
}
