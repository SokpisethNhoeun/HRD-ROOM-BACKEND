package org.hrdroom.hrdroombackend.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserNotification {
    private UUID userNotificationId;
    private Boolean isRead;
    private Instant readAt;
    private Instant createdAt;
    private UUID userId;
    private UUID notificationId;
}
