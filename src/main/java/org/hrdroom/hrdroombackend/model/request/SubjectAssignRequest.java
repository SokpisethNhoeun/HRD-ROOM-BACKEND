package org.hrdroom.hrdroombackend.model.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SubjectAssignRequest {
    @NotNull(message = "subjectIds is required")
    private List<UUID> subjectIds;
}
