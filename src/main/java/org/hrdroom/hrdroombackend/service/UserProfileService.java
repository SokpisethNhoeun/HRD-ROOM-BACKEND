package org.hrdroom.hrdroombackend.service;

import org.hrdroom.hrdroombackend.model.entity.FileMetaData;
import org.hrdroom.hrdroombackend.model.request.UserProfileUpdateRequest;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface UserProfileService {

    UserResponse getCurrentUserProfile();
    UserResponse getUserById(UUID userId);
    void updateUserProfile(UserProfileUpdateRequest user);
    FileMetaData uploadProfileImage(MultipartFile file);
}
