package org.hrdroom.hrdroombackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.model.entity.ChatMessage;
import org.hrdroom.hrdroombackend.model.request.ChatMessageRequest;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.service.ChatMessageService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
@Validated
public class ChatController {
    private final ChatMessageService chatMessageService;
    private final UserAuthenticated userAuthenticated;




    @Operation(summary = "fetch messages from room")
    @GetMapping("/rooms/{roomId}/messages")
    public ResponseEntity<ApiResponse<List<ChatMessage>>> getAllChatMessages(@PathVariable UUID roomId,@Positive @RequestParam(defaultValue = "1") int page, @Positive @RequestParam(defaultValue = "20") int size) {
        List<ChatMessage> chatMessages = chatMessageService.getAllChatMessages(roomId,page,size,userAuthenticated.getCurrentUser().getUserId());
        return ResponseEntity.ok(ApiResponse.success("Chat messages received ", chatMessages,HttpStatus.OK));
    }
    @Operation(summary = "fetch messages from room")
    @PostMapping("/rooms/{roomId}/messages")
    public ResponseEntity<ApiResponse<ChatMessage>> createMessage(@PathVariable UUID roomId, @Valid ChatMessageRequest request) {
        ChatMessage createMessage = chatMessageService.createMessage(roomId,request,userAuthenticated.getCurrentUser().getUserId());
        return ResponseEntity.ok(ApiResponse.success("Chat message created ", createMessage,HttpStatus.OK));
    }
}
