package org.hrdroom.hrdroombackend.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.utils.ValidationUtils;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CalendarEventRequest {
    @NotBlank(message = "title cannot be blank")
    @Size(min = 1, max = 100, message = "title should be between 1 and 100 characters")
    private String title;

    private String description;

    @NotNull(message = "startAt" + ValidationUtils.Messages.IS_REQUIRED)
    private Instant startAt;

    @NotNull(message = "endAt" + ValidationUtils.Messages.IS_REQUIRED)
    private Instant endAt;

    private UUID assessmentId;
    private UUID categoryId;
}
