package org.hrdroom.hrdroombackend.model.request.auth;

import jakarta.validation.constraints.NotBlank;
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
    @Size(min = 8, message = "password must be at least 8 characters")
    private String currentPassword;

    @NotBlank(message = "newPassword is required")
    @Size(min = 8, message = "password must be at least 8 characters")
    private String newPassword;

    @NotBlank(message = "confirmNewPassword is required")
    @Size(min = 8, message = "password must be at least 8 characters")
    private String confirmNewPassword;
}
