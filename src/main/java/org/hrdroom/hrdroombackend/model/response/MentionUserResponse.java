package org.hrdroom.hrdroombackend.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MentionUserResponse {
    private UUID userId;
    private String username;
    private String firstName;
    private String lastName;
    private String profileImageUrl;

}
