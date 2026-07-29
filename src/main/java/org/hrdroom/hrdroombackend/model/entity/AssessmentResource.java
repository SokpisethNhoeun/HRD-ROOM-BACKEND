package org.hrdroom.hrdroombackend.model.entity;

import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class AssessmentResource extends Resource{
    private String fileName;
    private UUID assessmentResourceId;
    private UUID assessmentId;
}
