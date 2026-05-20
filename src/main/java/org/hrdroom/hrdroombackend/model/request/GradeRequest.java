package org.hrdroom.hrdroombackend.model.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.utils.ValidationUtils;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GradeRequest {
    @NotNull(message = "submissionId" + ValidationUtils.Messages.IS_REQUIRED)
    private UUID submissionId;

    @NotNull(message = "score" + ValidationUtils.Messages.IS_REQUIRED)
    @Min(value = 0, message = "score must be at least 0")
    @Max(value = 100, message = "score must not exceed 100")
    private Double score;

    @Size(max = 1000, message = "feedback must not exceed 1000 characters")
    private String feedback;
}
