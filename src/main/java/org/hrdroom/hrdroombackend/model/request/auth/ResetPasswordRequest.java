package org.hrdroom.hrdroombackend.model.request.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ResetPasswordRequest {
    @NotBlank(message = "currentPassword is required")
    @Size(min = 8, message = "currentPassword must be at least 8 characters")
    private String currentPassword;

    @NotBlank(message = "newPassword is required")
    @Schema(example = "string")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
            message = "newPassword must be at least 8 characters long and include at least one uppercase letter, one lowercase letter, one number, and one special character.")
    private String newPassword;

    @NotBlank(message = "confirmNewPassword is required")
    @Schema(example = "string")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
            message = "confirmNewPassword must be at least 8 characters long and include at least one uppercase letter, one lowercase letter, one number, and one special character.")
    private String confirmNewPassword;
}
