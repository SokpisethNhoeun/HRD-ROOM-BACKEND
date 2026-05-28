package org.hrdroom.hrdroombackend.service.impl;

import app.knock.api.core.JsonValue;
import app.knock.api.models.recipients.RecipientRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hrdroom.hrdroombackend.model.entity.Notification;
import org.hrdroom.hrdroombackend.model.request.NotificationRequest;
import org.hrdroom.hrdroombackend.model.response.NotificationResponse;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.repository.NotificationRepository;
import org.hrdroom.hrdroombackend.service.NotificationService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final KnockAppService knockAppService;
    private final UserAuthenticated userAuthenticated;

    @Override
    @Transactional
    public void createNotification(NotificationRequest request) {
        UserResponse currentUser = userAuthenticated.getCurrentUser();
        UUID notificationId = UUID.randomUUID();
        
        Notification notification = Notification.builder()
                .notificationId(notificationId)
                .title(request.getTitle())
                .content(request.getContent())
                .type(request.getType())
                .build();
        
        notificationRepository.insertNotification(notification);
        
        if (request.getSendToUserIds() != null && !request.getSendToUserIds().isEmpty()) {
            for (UUID userId : request.getSendToUserIds()) {
                notificationRepository.insertUserNotification(userId, notificationId);
            }
            
            // Trigger Knock workflow
            List<RecipientRequest> recipients = request.getSendToUserIds().stream()
                    .map(id -> RecipientRequest.ofUserRecipient(id.toString()))
                    .collect(Collectors.toList());
            
            Map<String, JsonValue> data = new HashMap<>();
            data.put("title", JsonValue.from(request.getTitle()));
            data.put("content", JsonValue.from(request.getContent()));
            data.put("type", JsonValue.from(request.getType()));

            if (currentUser.getUserId() != null) {
                data.put("sender_id", JsonValue.from(currentUser.getUserId()));
            }
            if (currentUser.getFullName() != null) {
                data.put("sender_name", JsonValue.from(currentUser.getFullName()));
            }

            knockAppService.triggerWorkflow(request.getType().name(), null, recipients, data);

        }
    }

    @Override
    public List<NotificationResponse> getNotificationsByUserId(UUID userId) {
        return notificationRepository.findNotificationsByUserId(userId);
    }

    @Override
    @Transactional
    public void markAsRead(UUID userId, UUID notificationId) {
        notificationRepository.markAsRead(userId, notificationId);
    }

    @Override
    @Transactional
    public void markAllAsRead(UUID userId) {
        notificationRepository.markAllAsRead(userId);
    }

    @Override
    public long getUnreadCount(UUID userId) {
        return notificationRepository.countUnreadNotifications(userId);
    }

    @Override
    @Transactional
    public void deleteNotification(UUID userId, UUID notificationId) {
        notificationRepository.deleteUserNotification(userId, notificationId);
    }
}
