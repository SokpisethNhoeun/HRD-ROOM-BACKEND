package org.hrdroom.hrdroombackend.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.AssessmentStatus;

import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CurrentTaskResponse {
    private UUID assessmentId;
    private String taskName;
    private UUID classroomId;
    private String className;
    private String classroomAbbre;
    private Instant startAt;
    private Instant dueAt;
    private Integer submissionRate;
    private AssessmentStatus status;
}
