package org.hrdroom.hrdroombackend.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatMessageResponse {
    private UUID chatMessageId;
    private String content;
    private UUID senderUserId;
    private String senderUsername;
    private String senderFirstName;
    private String senderLastName;
    private String senderProfileImage;
    private List<MentionUserResponse>  mentionUsers;
    private Instant createdAt;
}
