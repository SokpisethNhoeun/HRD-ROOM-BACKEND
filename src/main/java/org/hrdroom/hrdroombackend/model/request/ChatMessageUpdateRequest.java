package org.hrdroom.hrdroombackend.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.utils.ValidationUtils;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageUpdateRequest {
    @NotBlank(message = "content" + ValidationUtils.Messages.IS_REQUIRED)
    @Size(max = 2000, message = "content must not exceed 2000 characters")
    private String content;
}
