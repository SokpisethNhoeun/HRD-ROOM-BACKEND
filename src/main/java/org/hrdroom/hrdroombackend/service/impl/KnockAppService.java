package org.hrdroom.hrdroombackend.service.impl;

import app.knock.api.client.KnockClient;
import app.knock.api.core.JsonValue;
import app.knock.api.models.recipients.RecipientRequest;
import app.knock.api.models.users.IdentifyUserRequest;
import app.knock.api.models.users.UserUpdateParams;
import app.knock.api.models.workflows.WorkflowTriggerParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class KnockAppService {

    private final KnockClient knockClient;

    public void syncUser(User user) {
        if (user == null) {
            log.warn("Attempted to sync a null user to Knock");
            return;
        }

        String knockId = null;
        if (user.getKeycloakUserId() != null) {
            knockId = user.getKeycloakUserId().toString();
        } else if (user.getUserId() != null) {
            knockId = user.getUserId().toString();
        }

        if (knockId == null) {
            log.warn("Cannot sync user {} to Knock: No valid identifier (keycloakUserId or userId) found.", user.getEmail());
            return;
        }

        log.debug("Syncing user to Knock: {} (ID: {})", user.getEmail(), knockId);

        try {
            IdentifyUserRequest identifyUserRequest = IdentifyUserRequest.builder()
                    .email(user.getEmail())
                    .name(user.getFullName())
                    .build();

            UserUpdateParams params = UserUpdateParams.builder()
                    .userId(knockId)
                    .identifyUserRequest(identifyUserRequest)
                    .build();

            knockClient.users().update(knockId, params);
            log.info("Successfully synced user to Knock: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to sync user to Knock: {} - Error: {}", user.getEmail(), e.getMessage());
        }
    }

    public void triggerWorkflow(String workflowKey, String actorId,
                                List<RecipientRequest> recipients, Map<String, JsonValue> data) {
        try {
            WorkflowTriggerParams.Data workflowTriggerParamsData = WorkflowTriggerParams.Data.builder()
                    .putAllAdditionalProperties(data)
                    .build();

            WorkflowTriggerParams request = WorkflowTriggerParams.builder()
                    .key(workflowKey)
                    .actor(actorId)
                    .recipients(recipients)
                    .data(workflowTriggerParamsData)
                    .build();

            knockClient.workflows().trigger(request);
            log.info("Successfully triggered Knock workflow: {}", workflowKey);
        } catch (Exception e) {
            log.error("Failed to trigger Knock workflow {}: {}", workflowKey, e.getMessage());
        }
    }
}
