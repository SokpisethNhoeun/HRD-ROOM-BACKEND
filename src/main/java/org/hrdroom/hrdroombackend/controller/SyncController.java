package org.hrdroom.hrdroombackend.controller;

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hrdroom.hrdroombackend.config.AppConfig;
import org.hrdroom.hrdroombackend.service.KeycloakSyncService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/"+ AppConfig.API_VERSION +"/sync")
@RequiredArgsConstructor
@Slf4j
@Hidden
public class SyncController {

    private final KeycloakSyncService keycloakSyncService;

    /**
     * Webhook endpoint called by Keycloak Event Listener SPI to synchronize user data.
     */

    @Tag(name = "Webhook API", description = "Webhook endpoint called by Keycloak Event Listener SPI")
    @PostMapping("/user")
    @Operation(description = "Webhook endpoint called by Keycloak Event Listener SPI to synchronize user data.")
    public void syncUser(@RequestBody Map<String, String> payload) {
        String userId = payload.get("userId");
        String eventType = payload.get("eventType");

        log.info("Received sync request from Keycloak for userId: {}, eventType: {}", userId, eventType);

        if (userId != null) {
            keycloakSyncService.syncUserByUserId(userId);
        }
    }
}
