package org.hrdroom.hrdroombackend.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private UUID userId;
    private UUID keycloakUserId;
    private String username;
    private String firstName;
    private String lastName;
    private String fullName;
    private String email;
    private String gender;
    private LocalDate dob;
    private String address;
    private String profileImage;
    private Boolean isVerified;
    private UUID roleId;
    private String role;
    private String timeZone;
    private OffsetDateTime lastLoginAt;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
