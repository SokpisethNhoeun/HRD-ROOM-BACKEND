package org.hrdroom.hrdroombackend.model.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.utils.ValidationUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmissionRequest {
    @NotNull(message = "assessmentId" + ValidationUtils.Messages.IS_REQUIRED)
    private UUID assessmentId;

    @Size(max = 2000, message = "link must not exceed 2000 characters")
    private String link;

    @Size(max = 2000, message = "studentNotes must not exceed 2000 characters")
    private String studentNotes;
}
