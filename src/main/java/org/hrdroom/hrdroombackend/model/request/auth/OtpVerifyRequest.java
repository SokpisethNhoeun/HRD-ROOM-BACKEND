package org.hrdroom.hrdroombackend.model.request.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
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
}
