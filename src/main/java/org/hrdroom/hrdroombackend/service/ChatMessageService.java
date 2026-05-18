package org.hrdroom.hrdroombackend.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.hrdroom.hrdroombackend.model.entity.ChatMessage;
import org.hrdroom.hrdroombackend.model.request.ChatMessageRequest;
import org.hrdroom.hrdroombackend.model.response.ChatMessageResponse;

import java.util.List;
import java.util.UUID;

public interface ChatMessageService {
    List<ChatMessageResponse> getAllChatMessages(UUID roomId, @Positive int page, @Positive int size);

    ChatMessageResponse createMessage(UUID roomId, @Valid ChatMessageRequest request);

    ChatMessage getMessageById(UUID messageId);

    UUID deleteMessage(UUID messageId);
}
