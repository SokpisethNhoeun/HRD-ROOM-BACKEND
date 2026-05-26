package org.hrdroom.hrdroombackend.model.request.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.utils.ValidationUtils;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ResetPasswordRequest {

    @NotBlank
    @NotNull(message = "token" + ValidationUtils.Messages.IS_REQUIRED)
    private String token;

    @NotBlank(message = "newPassword" + ValidationUtils.Messages.IS_REQUIRED)
    @Schema(example = "string")
    @Pattern(regexp = ValidationUtils.Regex.STRONG_PASSWORD,
            message = "newPassword" + ValidationUtils.Messages.STRONG_PASSWORD)
    private String newPassword;

    @NotBlank(message = "confirmNewPassword" + ValidationUtils.Messages.IS_REQUIRED)
    @Schema(example = "string")
    @Pattern(regexp = ValidationUtils.Regex.STRONG_PASSWORD,
            message = "confirmNewPassword" + ValidationUtils.Messages.STRONG_PASSWORD)
    private String confirmNewPassword;
}
