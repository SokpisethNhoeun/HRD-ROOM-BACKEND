package org.hrdroom.hrdroombackend.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hrdroom.hrdroombackend.config.KeycloakConfig;
import org.hrdroom.hrdroombackend.mapper.UserMapper;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.hrdroom.hrdroombackend.repository.RoleRepository;
import org.hrdroom.hrdroombackend.repository.UserRepository;
import org.hrdroom.hrdroombackend.service.KeycloakSyncService;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class KeycloakSyncServiceImpl implements KeycloakSyncService {

    private final Keycloak adminClient;
    private final KeycloakConfig keycloakConfig;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final KnockAppService knockAppService;

    private KeycloakSyncService self;

    @Autowired
    public void setSelf(@Lazy KeycloakSyncService self) {
        this.self = self;
    }

    /**
     * Synchronizes all users from Keycloak to the local database.
     */
    @Override
    public void syncAllUsers() {
        log.info("Starting Keycloak user synchronization...");

        List<UserRepresentation> keycloakUsers = adminClient.realm(keycloakConfig.getRealm())
                .users()
                .list();

        for (UserRepresentation kcUser : keycloakUsers) {
            try {
                self.syncUser(kcUser);
            } catch (Exception e) {
                log.error("Failed to sync user: {} ({})", kcUser.getUsername(), kcUser.getEmail(), e);
            }
        }

        log.info("Keycloak user synchronization completed. Processed {} users.", keycloakUsers.size());
    }

    /**
     * Synchronizes a single user from Keycloak to the local database.
     */
    @Override
    public void syncUserByUserId(String userId) {
        log.info("Syncing user with ID: {}", userId);
        try {
            UserRepresentation kcUser = adminClient.realm(keycloakConfig.getRealm())
                    .users()
                    .get(userId)
                    .toRepresentation();

            if (kcUser != null) {
                self.syncUser(kcUser);
                log.info("Successfully synced user: {}", kcUser.getEmail());
            }
        } catch (Exception e) {
            log.error("Failed to sync user with ID: {}", userId, e);
        }
    }

    @Override
    @Transactional
    public void syncUser(UserRepresentation kcUser) {
        UUID keycloakUserId = UUID.fromString(kcUser.getId());
        User existingUser = userRepository.findByKeycloakUserId(keycloakUserId);
        boolean foundByEmail = false;

        if (existingUser == null) {
            existingUser = userRepository.findByEmail(kcUser.getEmail());
            if (existingUser != null) {
                foundByEmail = true;
            }
        }

        String roleName = extractRole(kcUser);
        UUID roleId = roleRepository.findRoleIdByName(roleName);

        if(roleId == null) {
            roleId = roleRepository.insertRole(roleName);
        }

        String ayIdStr = extractAttribute(kcUser, "activeAcademicYearId");
        UUID ayId = (ayIdStr != null) ? UUID.fromString(ayIdStr) : null;

        String kcProfileImage = extractAttribute(kcUser, "profileImageUrl");

        String classroomIdStr = extractAttribute(kcUser, "classroomId");
        UUID classroomId = (classroomIdStr != null) ? UUID.fromString(classroomIdStr) : null;

        User user = User.builder()
                .keycloakUserId(keycloakUserId)
                .username(kcUser.getUsername())
                .firstName(kcUser.getFirstName())
                .lastName(kcUser.getLastName())
                .email(kcUser.getEmail())
                .isVerified(kcUser.isEmailVerified())
                .gender(extractGender(kcUser))
                .birthdate(extractDob(kcUser))
                .address(extractAttribute(kcUser, "address"))
                .profileImage(kcProfileImage)
                .roleId(roleId)
                .timeZone("Asia/Phnom_Penh")
                .academicYearId(ayId)
                .classroomId(classroomId)
                .build();

        if (existingUser == null) {
            userRepository.insertUser(user);
            log.debug("Inserted new user from Keycloak: {}", user.getEmail());
        } else if (foundByEmail) {
            user.setUserId(existingUser.getUserId());
            userRepository.updateUserByEmail(user);
            log.debug("Updated existing user (by email) from Keycloak: {}", user.getEmail());
        } else {
            user.setUserId(existingUser.getUserId());
            userRepository.updateUserByEmail(user); // Both methods now use email or we can use email as it's unique
            log.debug("Updated existing user (by Keycloak ID) from Keycloak: {}", user.getEmail());
        }

        knockAppService.syncUser(user);
    }

    @Override
    public String extractRole(UserRepresentation kcUser) {
        List<String> roles = adminClient.realm(keycloakConfig.getRealm())
                .users()
                .get(kcUser.getId())
                .roles()
                .realmLevel()
                .listAll()
                .stream()
                .map(RoleRepresentation::getName).toList();

        if (roles.contains("instructor") || roles.contains("teacher")) {
            return "teacher";
        }
        return "student";
    }

    @Override
    public String extractGender(UserRepresentation user) {
        String gender = extractAttribute(user, "gender");
        return (gender != null) ? gender.toUpperCase() : null;
    }

    @Override
    public String extractAttribute(UserRepresentation user, String attributeName) {
        if (user.getAttributes() == null || !user.getAttributes().containsKey(attributeName)) {
            return null;
        }
        List<String> values = user.getAttributes().get(attributeName);
        return (values != null && !values.isEmpty()) ? values.get(0) : null;
    }

    @Override
    public LocalDate extractDob(UserRepresentation user) {
        String dobStr = extractAttribute(user, "birthdate");
        if (dobStr == null) return null;
        try {
            return LocalDate.parse(dobStr);
        } catch (Exception e) {
            log.warn("Could not parse birthdate '{}' for user {}", dobStr, user.getEmail());
            return null;
        }
    }
}
