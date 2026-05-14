package org.hrdroom.hrdroombackend.utils.sync;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hrdroom.hrdroombackend.service.KeycloakSyncService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class KeycloakSyncScheduler {

    private final KeycloakSyncService keycloakSyncService;

    /**
     * Run synchronization every 30 minutes.
     * initialDelay: wait 10 seconds after startup before first run.
     */
    @Scheduled(fixedRate = 30 * 60 * 1000, initialDelay = 10000)
    public void scheduleUserSync() {
        log.info("Scheduled Keycloak sync started...");
        try {
            keycloakSyncService.syncAllUsers();
        } catch (Exception e) {
            log.error("Error during scheduled Keycloak sync", e);
        }
    }
}
