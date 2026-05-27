package org.hrdroom.hrdroombackend.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.utils.ValidationUtils;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubjectRequest {
    @NotBlank(message = "subjectName" + ValidationUtils.Messages.IS_REQUIRED)
    @Size(min = 2, max = 100, message = "subjectName must be between 2 and 100 characters")
    private String subjectName;

    @Size(max = 500, message = "description must not exceed 500 characters")
    private String description;
}
