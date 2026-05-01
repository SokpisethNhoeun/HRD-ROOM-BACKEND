package org.hrdroom.hrdroombackend.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private String id;
    private String firstName;
    private String lastName;
    private String dateOfBirth;
    private String address;
    private String profileImageUrl;
    private Boolean isVerified;

    private String email;
    private String role;
    private String username;

    private Date createdAt;
    private Date updatedAt;
}
