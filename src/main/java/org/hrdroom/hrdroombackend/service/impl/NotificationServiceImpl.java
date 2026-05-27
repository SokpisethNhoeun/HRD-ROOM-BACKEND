package org.hrdroom.hrdroombackend.service.impl;

import app.knock.api.core.JsonValue;
import app.knock.api.models.recipients.RecipientRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hrdroom.hrdroombackend.model.entity.Notification;
import org.hrdroom.hrdroombackend.model.request.NotificationRequest;
import org.hrdroom.hrdroombackend.model.response.NotificationResponse;
import org.hrdroom.hrdroombackend.repository.NotificationRepository;
import org.hrdroom.hrdroombackend.service.NotificationService;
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

    @Override
    @Transactional
    public void createNotification(NotificationRequest request) {
        UUID notificationId = UUID.randomUUID();
        
        Notification notification = Notification.builder()
                .notificationId(notificationId)
                .title(request.getTitle())
                .content(request.getContent())
                .type(request.getType())
                .build();
        
        notificationRepository.insertNotification(notification);
        
        if (request.getUserIds() != null && !request.getUserIds().isEmpty()) {
            for (UUID userId : request.getUserIds()) {
                notificationRepository.insertUserNotification(userId, notificationId);
            }
            
            // Trigger Knock workflow
            List<RecipientRequest> recipients = request.getUserIds().stream()
                    .map(id -> RecipientRequest.ofUserRecipient(id.toString()))
                    .collect(Collectors.toList());
            
            Map<String, JsonValue> data = new HashMap<>();
            data.put("title", JsonValue.from(request.getTitle()));
            data.put("content", JsonValue.from(request.getContent()));
            data.put("type", JsonValue.from(request.getType()));

            if (request.getSenderId() != null) {
                data.put("sender_id", JsonValue.from(request.getSenderId().toString()));
            }
            if (request.getSenderName() != null) {
                data.put("sender_name", JsonValue.from(request.getSenderName()));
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
