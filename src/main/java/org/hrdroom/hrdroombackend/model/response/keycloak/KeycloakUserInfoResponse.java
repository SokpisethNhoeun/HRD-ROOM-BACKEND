package org.hrdroom.hrdroombackend.model.response.keycloak;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDate;

@Data
public class KeycloakUserInfoResponse {

    @JsonProperty("sub")
    private String userId;

    @JsonProperty("email_verified")
    private Boolean emailVerified;

    private String name;

    @JsonProperty("preferred_username")
    private String username;

    @JsonProperty("given_name")
    private String firstName;

    @JsonProperty("family_name")
    private String lastName;

    private String email;

    private Integer generation;
    private String activeAcademicYearId;
    private String academicYearName;

    private String gender;
    private LocalDate birthdate;
    private String profileImageUrl;

    @JsonProperty("user_address")
    private String address;
}
