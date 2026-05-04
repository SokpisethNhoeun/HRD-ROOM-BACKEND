package org.hrdroom.hrdroombackend.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserResponse {

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("first_name")
    private String firstName;

    @JsonProperty("last_name")
    private String lastName;

    private String username;

    private String email;

    @JsonProperty("email_verified")
    private Boolean emailVerified;

    private String role;

    @JsonProperty("date_of_birth")
    private LocalDate dateOfBirth;

    private String address;

    private String gender;

    @JsonProperty("profile_image_url")
    private String profileImageUrl;

    @JsonProperty("active_academic_year_id")
    private String activeAcademicYearId;

    @JsonProperty("academic_year_name")
    private String academicYearName;
    private Integer generation;
}
