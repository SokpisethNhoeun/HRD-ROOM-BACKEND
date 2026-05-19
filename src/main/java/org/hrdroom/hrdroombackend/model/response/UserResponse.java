package org.hrdroom.hrdroombackend.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.model.entity.AcademicYear;

import java.time.LocalDate;
import java.util.UUID;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserResponse {
    private UUID userId;
    private String username;
    private String firstName;
    private String lastName;
    private String email;
    private Boolean isVerified;
    private String gender;
    private LocalDate birthdate;
    private String address;
    private String profileImageUrl;
    private String role;
    private ActiveAcademicYearResponse activeAcademicYearId;
}
