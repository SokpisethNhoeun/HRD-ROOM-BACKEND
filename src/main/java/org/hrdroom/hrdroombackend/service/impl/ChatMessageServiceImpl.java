package org.hrdroom.hrdroombackend.service.impl;

import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.model.entity.ChatMessage;
import org.hrdroom.hrdroombackend.model.request.ChatMessageRequest;
import org.hrdroom.hrdroombackend.repository.ChatMessageRepository;
import org.hrdroom.hrdroombackend.service.ChatMessageService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatMessageServiceImpl implements ChatMessageService {
    private final ChatMessageRepository chatMessageRepository;
    @Override
    public List<ChatMessage> getAllChatMessages(UUID roomId, int page, int size,UUID userId) {
        int offset = (page - 1) * size;
        return chatMessageRepository.getAllChatMessages(roomId,offset,size,userId);
    }

    @Override
    public ChatMessage createMessage(UUID roomId, ChatMessageRequest request, UUID UserId) {
        return chatMessageRepository.createMessage(roomId,request,UserId);
    }
}
