package org.hrdroom.hrdroombackend.model.request.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.OTP_ACTION;
import org.hrdroom.hrdroombackend.utils.ValidationUtils;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OtpVerifyRequest {
    @NotBlank(message = "email" + ValidationUtils.Messages.IS_REQUIRED)
    @Email(message = "email" + ValidationUtils.Messages.FORMAT_IS_INVALID)
    private String email;

    @NotBlank(message = "code" + ValidationUtils.Messages.IS_REQUIRED)
    private String code;

    @NotNull(message = "action" + ValidationUtils.Messages.IS_REQUIRED)
    @Pattern(regexp = ValidationUtils.Regex.OTP_ACTION, message = "action invalid format")
    @Schema(example = "REGISTRATION")
    private String action;
}
