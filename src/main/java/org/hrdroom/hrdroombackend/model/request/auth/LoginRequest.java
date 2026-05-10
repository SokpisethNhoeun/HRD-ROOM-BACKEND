package org.hrdroom.hrdroombackend.model.request.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.utils.ValidationUtils;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LoginRequest{
        @NotBlank(message = "email" + ValidationUtils.Messages.IS_REQUIRED)
        @Email(message = "email" + ValidationUtils.Messages.FORMAT_IS_INVALID)
        private String email;

        @NotBlank(message = "password" + ValidationUtils.Messages.IS_REQUIRED)
        @Schema(example = "string")
        @Pattern(regexp = ValidationUtils.Regex.STRONG_PASSWORD,
                message = "Password" + ValidationUtils.Messages.STRONG_PASSWORD)
        private String password;
}
