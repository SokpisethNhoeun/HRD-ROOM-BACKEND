package org.hrdroom.hrdroombackend.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.ReportType;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Report {
    private UUID reportId;
    private String title;
    private ReportType reportType;
    private String reportData;
    private Instant startDate;
    private Instant endDate;
    private Instant generatedAt;
    private Boolean isDeleted;
    private UUID userId;
    private UUID assessmentId;
    private UUID classroomId;
    private UUID subjectId;
    private List<UUID> classroomIds;
}
