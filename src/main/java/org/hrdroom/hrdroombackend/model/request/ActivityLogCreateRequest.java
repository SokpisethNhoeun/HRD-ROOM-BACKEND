package org.hrdroom.hrdroombackend.model.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.UserActivityLogActionType;
import org.hrdroom.hrdroombackend.utils.ValidationUtils;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActivityLogCreateRequest {

    @NotNull(message = "type" + ValidationUtils.Messages.IS_REQUIRED)
    private UserActivityLogActionType type;

    private Map<String, Object> metadata;
}
