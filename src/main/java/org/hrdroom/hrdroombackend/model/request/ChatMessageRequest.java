package org.hrdroom.hrdroombackend.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.utils.ValidationUtils;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageRequest {
    @NotBlank(message = "content" + ValidationUtils.Messages.IS_REQUIRED)
    @Size(max = 2000, message = "content must not exceed 2000 characters")
    private String content;

    @Size(max = 20, message = "cannot mention more than 20 users")
    private List<UUID> mentionUserIds;
}
