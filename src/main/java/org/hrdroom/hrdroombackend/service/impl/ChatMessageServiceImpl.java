package org.hrdroom.hrdroombackend.service.impl;

import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.exception.ForbiddenAccessException;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.model.entity.ChatMessage;
import org.hrdroom.hrdroombackend.model.request.ChatMessageRequest;
import org.hrdroom.hrdroombackend.model.response.ChatMessageResponse;
import org.hrdroom.hrdroombackend.repository.ChatMessageRepository;
import org.hrdroom.hrdroombackend.service.ChatMessageService;
import org.hrdroom.hrdroombackend.service.UserProfileService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatMessageServiceImpl implements ChatMessageService {
    private final ChatMessageRepository chatMessageRepository;
    private final UserAuthenticated userAuthenticated;
    private final UserProfileService userProfileService;

    @Override
    public List<ChatMessageResponse> getAllChatMessages(UUID roomId, int page, int size) {
        UUID userId = userAuthenticated.getCurrentUser().getUserId();
        int offset = (page - 1) * size;
        return chatMessageRepository.getAllChatMessages(roomId, offset, size, userId);
    }

    @Override
    public ChatMessageResponse createMessage(UUID roomId, ChatMessageRequest request) {
        UUID userId = userAuthenticated.getCurrentUser().getUserId();
        ChatMessageResponse chatMessage= chatMessageRepository.createMessage(roomId, request, userId);
         if(request.getMentionUserIds()!=null && !request.getMentionUserIds().isEmpty()){

             for (UUID mentionUserId:
                  request.getMentionUserIds()) {

                 chatMessageRepository.createMention(chatMessage.getChatMessageId(),mentionUserId);

             }

         }
        return chatMessage;
    }

    @Override
    public ChatMessage getMessageById(UUID messageId) {
        UUID userId = userAuthenticated.getCurrentUser().getUserId();
        ChatMessage message = chatMessageRepository.getMessageById(messageId, userId);
        if (message == null) {
            throw new ResourceNotFoundException("Chat message not found or you are not a participant in this room");
        }
        return message;
    }

    @Override
    public UUID deleteMessage(UUID messageId) {
        UUID userId = userAuthenticated.getCurrentUser().getUserId();
        
        // First check if the message exists and user is a participant
        ChatMessage message = chatMessageRepository.getMessageById(messageId, userId);
        if (message == null) {
            throw new ResourceNotFoundException("Chat message not found or you are not a participant in this room");
        }

        // Check ownership
        if (!message.getUserId().equals(userId)) {
            throw new ForbiddenAccessException("You can only delete your own messages");
        }

        UUID roomId = message.getMeetingRoomId();

        int deletedRows = chatMessageRepository.deleteMessage(messageId, userId);
        if (deletedRows == 0) {
            throw new ForbiddenAccessException("Failed to delete message. You may not be the owner.");
        }
        return roomId;
    }
}
