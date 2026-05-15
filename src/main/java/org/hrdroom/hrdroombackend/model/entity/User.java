package org.hrdroom.hrdroombackend.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Date;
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
    private LocalDate birthdate;
    private String address;
    private String profileImage;
    private Boolean isVerified;
    private UUID roleId;
    private String timeZone;
    private Date lastLoginAt;
    private Instant createdAt;
    private Instant updatedAt;
    private AcademicYear activeAcademicYearId;
}
