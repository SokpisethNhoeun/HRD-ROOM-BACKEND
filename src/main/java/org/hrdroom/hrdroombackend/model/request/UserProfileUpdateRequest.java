package org.hrdroom.hrdroombackend.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import org.hrdroom.hrdroombackend.utils.ValidationUtils;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserProfileUpdateRequest {

    @Pattern(
            regexp = ValidationUtils.Regex.STRING_14_CHARS,
            message = "firstName" + ValidationUtils.Messages.STRING_14_CHARS)
    @Schema(example = "string")
    @NotBlank(message = "firstName" + ValidationUtils.Messages.IS_REQUIRED)
    private String firstName;

    @Pattern(
            regexp = ValidationUtils.Regex.STRING_14_CHARS,
            message = "lastName" + ValidationUtils.Messages.STRING_14_CHARS)
    @Schema(example = "string")
    @NotBlank(message = "lastName" + ValidationUtils.Messages.IS_REQUIRED)
    private String lastName;

    @NotNull(message = "gender" + ValidationUtils.Messages.IS_REQUIRED)
    @Pattern(regexp = ValidationUtils.Regex.GENDER, message = "gender" + ValidationUtils.Messages.FORMAT_IS_INVALID)
    @Schema(example = "string")
    private String gender;

    private String address;

    @Pattern(
            regexp = ValidationUtils.Regex.URL,
            message = "profileImageUrl" + ValidationUtils.Messages.FORMAT_IS_INVALID)
    @Schema(example = "https://example.com")
    @NotBlank(message = "lastName" + ValidationUtils.Messages.IS_REQUIRED)
    private String profileImageUrl;

    @NotNull(message = "dateOfBirth" + ValidationUtils.Messages.IS_REQUIRED)
    @Schema(example = "2000-01-31")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate birthdate;
}
