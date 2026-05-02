package org.hrdroom.hrdroombackend.model.request.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
    @Size(min = 2, max = 15, message = "firstName must be between 2 and 15 characters")
    private String firstName;

    @NotBlank(message = "lastName is required")
    @Size(min = 2, max = 15, message = "lastName must be between 2 and 15 characters")
    private String lastName;

    @NotBlank(message = "password is required")
    @Size(min = 8, message = "password must be at least 8 characters")
    private String password;

    @NotNull(message = "dateOfBirth is required")
    @Schema(example = "2000-01-31")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateOfBirth;

    @NotBlank(message = "email is required")
    @Email(message = "email format is invalid")
    private String email;

    @NotNull(message = "gender is required")
    private UserGender gender;
}