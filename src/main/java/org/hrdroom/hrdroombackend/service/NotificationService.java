package org.hrdroom.hrdroombackend.service;

import org.hrdroom.hrdroombackend.model.request.NotificationRequest;
import org.hrdroom.hrdroombackend.model.response.NotificationResponse;

import java.util.List;
import java.util.UUID;

public interface NotificationService {
    void createNotification(NotificationRequest request);
    List<NotificationResponse> getNotificationsByUserId(UUID userId);
    void markAsRead(UUID userId, UUID notificationId);
    void markAllAsRead(UUID userId);
    long getUnreadCount(UUID userId);
    void deleteNotification(UUID userId, UUID notificationId);
}
