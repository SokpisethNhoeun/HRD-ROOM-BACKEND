package org.hrdroom.hrdroombackend.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.hrdroom.hrdroombackend.model.request.ChatMessageRequest;
import org.hrdroom.hrdroombackend.model.response.ChatMessageResponse;

import java.util.List;
import java.util.UUID;

public interface ChatMessageService {
    List<ChatMessageResponse> getAllChatMessages(UUID meetingRoomId, @Positive int page, @Positive int size);

    ChatMessageResponse createMessage(UUID meetingRoomId, @Valid ChatMessageRequest request);

    ChatMessageResponse getMessageById(UUID meetingRoomId,UUID messageId);

    void deleteMessage(UUID meetingRoomId , UUID messageId);
}
