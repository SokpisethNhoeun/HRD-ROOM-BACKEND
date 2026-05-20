package org.hrdroom.hrdroombackend.model.request;

import jakarta.validation.constraints.NotBlank;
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
public class MeetingRoomRequest {
    @NotBlank(message = "title" + ValidationUtils.Messages.IS_REQUIRED)
    @Size(min = 1, max = 255, message = "title must be between 1 and 255 characters")
    private String title;

    @NotNull(message = "assessmentId" + ValidationUtils.Messages.IS_REQUIRED)
    private UUID assessmentId;
}
