package org.hrdroom.hrdroombackend.service.impl;

import jakarta.ws.rs.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.exception.BadRequestException;
import org.hrdroom.hrdroombackend.exception.ForbiddenAccessException;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.model.enumeration.NotificationType;
import org.hrdroom.hrdroombackend.model.request.ChatMessageRequest;
import org.hrdroom.hrdroombackend.model.request.NotificationRequest;
import org.hrdroom.hrdroombackend.model.request.ChatMessageUpdateRequest;
import org.hrdroom.hrdroombackend.model.response.ChatMessageResponse;
import org.hrdroom.hrdroombackend.repository.ChatMessageRepository;
import org.hrdroom.hrdroombackend.service.ChatMessageService;
import org.hrdroom.hrdroombackend.service.MeetingRoomService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ChatMessageServiceImpl implements ChatMessageService {
    private final ChatMessageRepository chatMessageRepository;
    private final UserAuthenticated userAuthenticated;
    private final MeetingRoomService meetingRoomService;
    private final org.hrdroom.hrdroombackend.service.NotificationService notificationService;

    @Override
    public List<ChatMessageResponse> getAllChatMessages(UUID roomId, int page, int size) {
        if (!meetingRoomService.canJoinMeetingRoom(roomId)){
            throw new BadRequestException("you don't have permission to meeting room");
        }
        int offset = (page - 1) * size;
        return chatMessageRepository.getAllChatMessages(roomId, offset, size);
    }

    @Override
    public ChatMessageResponse createMessage(UUID roomId, ChatMessageRequest request) {
        UUID userId = userAuthenticated.getCurrentUser().getUserId();

        if (!meetingRoomService.canJoinMeetingRoom(roomId)) {
            throw new BadRequestException("You don't have permission to meeting room");
        }

        ChatMessageResponse chatMessage =
                chatMessageRepository.createMessage(roomId, request, userId);

        if (request.getMentionUserIds() != null && !request.getMentionUserIds().isEmpty()) {
            Set<UUID> mentionUserIds = new HashSet<>(request.getMentionUserIds());
            List<String> recipients = new java.util.ArrayList<>();

            for (UUID mentionUserId : mentionUserIds) {
                chatMessageRepository.createMention(
                        chatMessage.getChatMessageId(),
                        mentionUserId
                );
                recipients.add(mentionUserId.toString());
            }

            notificationService.createNotification(NotificationRequest.builder()
                    .title("You were mentioned")
                    .content("You were mentioned in a chat message: \"" + request.getContent() + "\"")
                    .type(NotificationType.MENTION)
                    .senderId(userId)
                    .senderName(userAuthenticated.getCurrentUser().getFullName())
                    .userIds(new ArrayList<>(mentionUserIds))
                    .build());
        }

        return chatMessageRepository.getMessageById(
                roomId,
                chatMessage.getChatMessageId()
        );
    }

    @Override
    public ChatMessageResponse getMessageById(UUID roomId,UUID messageId) {
        if (!meetingRoomService.canJoinMeetingRoom(roomId)){
            throw new NotFoundException("you don't have permission to meeting room");
        }
        ChatMessageResponse message = chatMessageRepository.getMessageById(roomId,messageId);
        if (message == null) {
            throw new ResourceNotFoundException("Chat message not found in this room");
        }
        return message;
    }

    @Override
    public ChatMessageResponse updateMessage(UUID roomId, UUID messageId, ChatMessageUpdateRequest request) {
        UUID userId = userAuthenticated.getCurrentUser().getUserId();

        if (!meetingRoomService.canJoinMeetingRoom(roomId)) {
            throw new BadRequestException("You don't have permission to meeting room");
        }

        ChatMessageResponse existing = chatMessageRepository.getMessageById(roomId, messageId);
        if (existing == null) {
            throw new ResourceNotFoundException("Chat message not found in this room");
        }

        if (!existing.getSenderUserId().equals(userId)) {
            throw new ForbiddenAccessException("You can only edit your own messages");
        }

        int updated = chatMessageRepository.updateMessage(roomId, messageId, userId, request.getContent());
        if (updated == 0) {
            throw new ForbiddenAccessException("Failed to update message");
        }

        return chatMessageRepository.getMessageById(roomId, messageId);
    }

    @Override
    public List<ChatMessageResponse> searchMessages(UUID roomId, String q, int page, int size) {
        if (!meetingRoomService.canJoinMeetingRoom(roomId)) {
            throw new BadRequestException("you don't have permission to meeting room");
        }
        if (q == null || q.isBlank()) {
            throw new BadRequestException("search query 'q' must not be blank");
        }
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        long offsetLong = (long) (safePage - 1) * safeSize;
        int offset = offsetLong > Integer.MAX_VALUE ? 0 : (int) offsetLong;
        String trimmed = q.trim();
        if (trimmed.length() > 200) trimmed = trimmed.substring(0, 200);
        return chatMessageRepository.searchMessages(roomId, trimmed, offset, safeSize);
    }

    @Override
    public void deleteMessage(UUID roomId , UUID messageId) {
        UUID userId = userAuthenticated.getCurrentUser().getUserId();
        
        // First check if the message exists and user is a participant
        ChatMessageResponse message = chatMessageRepository.getMessageById(roomId, messageId);
        if (message == null) {
            throw new ResourceNotFoundException("Chat message not found or you are not a participant in this room");
        }

        // Check ownership
        if (!message.getSenderUserId().equals(userId)) {
            throw new ForbiddenAccessException("You can only delete your own messages");
        }

        int deletedRows = chatMessageRepository.deleteMessage(messageId, userId);
        if (deletedRows == 0) {
            throw new ForbiddenAccessException("Failed to delete message. You may not be the owner.");
        }
    }
}
