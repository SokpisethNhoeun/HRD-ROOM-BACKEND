package org.hrdroom.hrdroombackend.model.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssessmentAssignRequest {
    @NotNull(message = "Classroom ID is required")
    private List<UUID> classroomId;

    @NotNull(message = "Assessment ID is required")
    private UUID assessmentId;
}
