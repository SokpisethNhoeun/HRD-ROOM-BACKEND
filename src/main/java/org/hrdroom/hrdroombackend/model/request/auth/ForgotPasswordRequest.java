package org.hrdroom.hrdroombackend.model.request.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.utils.ValidationUtils;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ForgotPasswordRequest {
    @NotBlank(message = "email" + ValidationUtils.Messages.IS_REQUIRED)
    @Email(message = "email" + ValidationUtils.Messages.FORMAT_IS_INVALID)
    private String email;
}
