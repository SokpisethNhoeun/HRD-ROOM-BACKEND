package org.hrdroom.hrdroombackend.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserResponse {
    private UUID userId;
    private String username;
    private String firstName;
    private String lastName;
    private String fullName;
    private String email;
    private Boolean isVerified;
    private String gender;
    private LocalDate birthdate;
    private String address;
    private String profileImageUrl;
    private String role;
    private ActiveAcademicYearResponse activeAcademicYearId;
    private ClassroomProfileResponse classroom;
    private List<String> taughtSubjects;;
    private Long generation;
    private List<ClassroomProfileResponse> taughtClassrooms;
}
