package org.hrdroom.hrdroombackend.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskBasedReportRequest {
    @NotBlank
    @Size(max = 150)
    private String title;

    @NotNull
    private UUID assessmentId;

    @NotEmpty
    private List<UUID> classroomIds;

    @NotNull
    private LocalDate startDate;

    @NotNull
    private LocalDate endDate;
}
