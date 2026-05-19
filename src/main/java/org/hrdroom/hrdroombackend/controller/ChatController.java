package org.hrdroom.hrdroombackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.model.entity.ChatMessage;
import org.hrdroom.hrdroombackend.model.request.ChatMessageRequest;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.model.response.ChatMessageResponse;
import org.hrdroom.hrdroombackend.service.ChatMessageService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
@Validated
@Tag(name = "Chat message", description = "Endpoints for chat message")
public class ChatController {
    private final ChatMessageService chatMessageService;
    private final SimpMessagingTemplate messagingTemplate;

    @Operation(summary = "get all messages from meeting rooms")
    @GetMapping("/meeting-room/{meetingRoomId}/messages")
    public ResponseEntity<ApiResponse<List<ChatMessageResponse>>> getAllChatMessages(@PathVariable UUID meetingRoomId,@Positive @RequestParam(defaultValue = "1") int page, @Positive @RequestParam(defaultValue = "20") int size) {
        List<ChatMessageResponse> chatMessages = chatMessageService.getAllChatMessages(meetingRoomId,page,size);
        return ResponseEntity.ok(ApiResponse.success("Chat messages received ", chatMessages,HttpStatus.OK));
    }

    @Operation(summary = "create message in meeting room")
    @PostMapping("/meeting-room/{meetingRoomId}/messages")
    public ResponseEntity<ApiResponse<ChatMessageResponse>> createMessage(@PathVariable UUID meetingRoomId, @Valid @RequestBody ChatMessageRequest request) {
        ChatMessageResponse createMessage = chatMessageService.createMessage(meetingRoomId, request);

        // Broadcast to WebSocket subscribers
        messagingTemplate.convertAndSend("/topic/meeting-room/" + meetingRoomId + "/messages", createMessage);

        return ResponseEntity.ok(ApiResponse.success("Chat message created ", createMessage, HttpStatus.OK));
    }

    @Operation(summary = "delete a chat message")
    @DeleteMapping("/meeting-room/{meetingRoomId}")
    public ResponseEntity<ApiResponse<Void>> deleteMessage(@PathVariable UUID meetingRoomId ,@RequestParam UUID messageId) {
         chatMessageService.deleteMessage(meetingRoomId,messageId);

        // Broadcast deletion event (send the messageId that was deleted)
        messagingTemplate.convertAndSend("/topic/meeting-room/" + meetingRoomId + "/messages/delete", messageId);

        return ResponseEntity.ok(ApiResponse.success("Chat message deleted successfully", null, HttpStatus.OK));
    }
}
