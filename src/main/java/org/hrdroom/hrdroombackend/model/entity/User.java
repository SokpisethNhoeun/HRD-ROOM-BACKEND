package org.hrdroom.hrdroombackend.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.UserGender;

import java.time.Instant;
import java.time.LocalDate;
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
    private String email;
    private UserGender gender;
    private LocalDate birthdate;
    private String address;
    private String profileImage;
    private Boolean isVerified;
    private Boolean isDeleted;
    private Instant lastLoginAt;
    private String timeZone;
    private Instant createdAt;
    private Instant updatedAt;
    private UUID roleId;
    private UUID academicYearId;
    private UUID classroomId;

    public String getFullName() {
        return firstName + " " + lastName;
    }
}
