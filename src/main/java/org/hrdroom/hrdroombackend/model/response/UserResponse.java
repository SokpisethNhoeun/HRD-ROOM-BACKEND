package org.hrdroom.hrdroombackend.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Map;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserResponse {

    @JsonProperty("sub")
    private String id;

    @JsonProperty("given_name")
    private String firstName;

    @JsonProperty("family_name")
    private String lastName;

    @JsonProperty("preferred_username")
    private String username;

    private String email;

    @JsonProperty("email_verified")
    private Boolean emailVerified;

    private String role;

    @JsonProperty("birthdate")
    private LocalDate dateOfBirth;

    private Map<String, Object> address;

    private String gender;

    @JsonProperty("profile_image_url")
    private String profileImageUrl;
}
