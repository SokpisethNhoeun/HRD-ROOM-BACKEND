package org.hrdroom.hrdroombackend.model.request.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.UserGender;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RegisterRequest {

    @NotBlank(message = "firstName is required")
    @Schema(example = "string")
    @Pattern(
            regexp = "^[A-Z][a-zA-Z]{1,14}$",
            message = "firstName must start with a capital letter, contain only letters, and be between 2 and 15 characters"
    )
    private String firstName;

    @NotBlank(message = "lastName is required")
    @Schema(example = "string")
    @Pattern(
            regexp = "^[A-Z][a-zA-Z]{1,14}$",
            message = "lastName must start with a capital letter, contain only letters, and be between 2 and 15 characters"
    )
    private String lastName;

    @NotBlank(message = "password is required")
    @Schema(example = "string")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
            message = "Password must be at least 8 characters long and include at least one uppercase letter, one lowercase letter, one number, and one special character.")
    private String password;

    @NotNull(message = "dateOfBirth is required")
    @Schema(example = "2000-01-31")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateOfBirth;

    @NotBlank(message = "email is required")
    @Email(message = "email format is invalid")
    private String email;

    @NotNull(message = "gender is required")
    @Pattern(regexp = "^(male|female|FEMALE|MALE)$", message = "Invalid gender")
    private String gender;
}