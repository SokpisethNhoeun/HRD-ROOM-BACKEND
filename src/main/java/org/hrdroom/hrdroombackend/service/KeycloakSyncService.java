package org.hrdroom.hrdroombackend.service;

import org.keycloak.representations.idm.UserRepresentation;

import java.time.LocalDate;

public interface KeycloakSyncService {

    void syncAllUsers();
    void syncUserByUserId(String userId);

    void syncUser(UserRepresentation kcUser);
    String extractRole(UserRepresentation kcUser);
    String extractGender(UserRepresentation user);
    String extractAttribute(UserRepresentation user, String attributeName);
    LocalDate extractDob(UserRepresentation user);
}
