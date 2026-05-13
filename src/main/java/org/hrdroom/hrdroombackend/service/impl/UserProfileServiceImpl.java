package org.hrdroom.hrdroombackend.service.impl;

import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.config.KeycloakConfig;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.mapper.UserMapper;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.hrdroom.hrdroombackend.model.request.UserProfileUpdateRequest;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.repository.UserRepository;
import org.hrdroom.hrdroombackend.service.UserProfileService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserProfileServiceImpl implements UserProfileService {

    private final UserAuthenticated userAuthenticated;
    private final UserMapper userMapper;
    private final UserRepository userRepository;
    private final Keycloak adminClient;
    private final KeycloakConfig keycloakConfig;

    @Override
    public UserResponse getCurrentUserProfile() {
        return userMapper.toUserResponse(userAuthenticated.getCurrentUser());
    }

    @Override
    public UserResponse getUserById(UUID userId) {

        User user = userRepository.findUserById(userId);

        if (user == null) {
            throw new ResourceNotFoundException("User not found");
        }

        return userMapper.toUserResponse(user);
    }

    @Transactional
    @Override
    public void updateUserProfile(UserProfileUpdateRequest userRequest) {
        User currentUser = userAuthenticated.getCurrentUser();
        UUID userId = currentUser.getKeycloakUserId();

        // 1. Update Keycloak
        UserRepresentation kcUser = adminClient.realm(keycloakConfig.getRealm())
                .users()
                .get(userId.toString())
                .toRepresentation();

        kcUser.setFirstName(userRequest.getFirstName());
        kcUser.setLastName(userRequest.getLastName());

        Map<String, List<String>> attributes = kcUser.getAttributes();
        if (attributes == null) {
            attributes = new HashMap<>();
        }
        attributes.put("gender", List.of(userRequest.getGender().toLowerCase()));
        attributes.put("birthdate", List.of(userRequest.getBirthdate().toString()));
        attributes.put("address", List.of(userRequest.getAddress() != null ? userRequest.getAddress() : ""));
        attributes.put("profile_image", List.of(userRequest.getProfileImageUrl() != null ? userRequest.getProfileImageUrl() : ""));
        kcUser.setAttributes(attributes);

        adminClient.realm(keycloakConfig.getRealm()).users().get(userId.toString()).update(kcUser);
        
        // 2. Update local DB
        String fullName = userRequest.getFirstName() + " " + userRequest.getLastName();
        
        User userUpdate = User.builder()
                .firstName(userRequest.getFirstName())
                .lastName(userRequest.getLastName())
                .fullName(fullName)
                .gender(userRequest.getGender())
                .dob(userRequest.getBirthdate())
                .address(userRequest.getAddress())
                .profileImage(userRequest.getProfileImageUrl())
                .build();

        userRepository.updateUserById(userId, userUpdate);
    }
}
