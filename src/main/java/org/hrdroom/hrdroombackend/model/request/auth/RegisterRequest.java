package org.hrdroom.hrdroombackend.model.request.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.utils.ValidationUtils;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RegisterRequest {

    @NotBlank(message = "firstName" + ValidationUtils.Messages.IS_REQUIRED)
    @Schema(example = "string")
    @Pattern(
            regexp = ValidationUtils.Regex.STRING_14_CHARS,
            message = "firstName" + ValidationUtils.Messages.STRING_14_CHARS
    )
    private String firstName;

    @NotBlank(message = "lastName" + ValidationUtils.Messages.IS_REQUIRED)
    @Schema(example = "string")
    @Pattern(
            regexp = ValidationUtils.Regex.STRING_14_CHARS,
            message = "lastName" + ValidationUtils.Messages.STRING_14_CHARS
    )
    private String lastName;

    @NotBlank(message = "password" + ValidationUtils.Messages.IS_REQUIRED)
    @Schema(example = "string")
    @Pattern(regexp = ValidationUtils.Regex.STRONG_PASSWORD,
            message = "Password" + ValidationUtils.Messages.STRONG_PASSWORD)
    private String password;

    @NotNull(message = "birthdate" + ValidationUtils.Messages.IS_REQUIRED)
    @Schema(example = "2000-01-31")
    @Pattern(regexp = ValidationUtils.Regex.BIRTHDATE, message = "birthdate" + ValidationUtils.Messages.FORMAT_IS_INVALID)
    private String birthdate;

    @NotBlank(message = "email" + ValidationUtils.Messages.IS_REQUIRED)
    @Email(message = "email" + ValidationUtils.Messages.FORMAT_IS_INVALID)
    private String email;

    @NotNull(message = "gender" + ValidationUtils.Messages.IS_REQUIRED)
    @Pattern(regexp = ValidationUtils.Regex.GENDER,
            message = "gender" + ValidationUtils.Messages.FORMAT_IS_INVALID)
    private String gender;

    @Size(max = 500)
    private String address;

    @NotNull(message = "classroomId" + ValidationUtils.Messages.IS_REQUIRED)
    private UUID classroomId;
}