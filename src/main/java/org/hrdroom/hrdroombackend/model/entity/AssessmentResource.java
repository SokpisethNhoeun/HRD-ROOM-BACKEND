package org.hrdroom.hrdroombackend.model.entity;

import lombok.*;

import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssessmentResource extends Resource{
    private UUID assessmentResourceId;
    private UUID assessmentId;
}
