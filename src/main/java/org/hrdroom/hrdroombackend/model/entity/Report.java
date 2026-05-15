package org.hrdroom.hrdroombackend.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.ReportType;

import java.time.Instant;
import java.util.UUID;

@Data 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder
public class Report {
    private UUID reportId;
    private String title;
    private ReportType reportType; // ENUM
    private String reportData; // JSONB as String
    private Instant startAt;
    private Instant endAt;
    private Instant generatedAt;
    private Boolean isDeleted;
    private UUID classroomId;
    private UUID subjectId;
    private UUID taskId;
    private UUID userId;
}
