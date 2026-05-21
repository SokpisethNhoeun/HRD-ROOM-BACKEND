package org.hrdroom.hrdroombackend.model.request;

import jakarta.validation.constraints.NotNull;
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
public class WorkSessionRequest {
    @NotNull(message = "assessmentId" + ValidationUtils.Messages.IS_REQUIRED)
    private UUID assessmentId;

//    @NotNull(message = "startedAt" + ValidationUtils.Messages.IS_REQUIRED)
//    private Instant startedAt;
//
//    @NotNull(message = "endedAt" + ValidationUtils.Messages.IS_REQUIRED)
//    private Instant endedAt;
}
