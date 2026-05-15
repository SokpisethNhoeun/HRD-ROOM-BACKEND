package org.hrdroom.hrdroombackend.service;

import org.hrdroom.hrdroombackend.model.request.UserProfileUpdateRequest;
import org.hrdroom.hrdroombackend.model.response.UserResponse;

import java.util.UUID;

public interface UserProfileService {

    UserResponse getCurrentUserProfile();
    UserResponse getUserById(UUID userId);
    void updateUserProfile(UserProfileUpdateRequest user);
}
