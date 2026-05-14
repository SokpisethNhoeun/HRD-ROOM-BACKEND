package org.hrdroom.hrdroombackend.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
    private String fullName;
    private String email;
    private Boolean isVerified;
    private String gender;
    private LocalDate dob;
    private String address;
    private String profileImage;
    private String role;
    
    // Kept for backward compatibility or potential future use if needed, 
    // but entity doesn't have them currently
    private String activeAcademicYearId;
    private String academicYearName;
    private Integer generation;
}
