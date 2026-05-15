package org.hrdroom.hrdroombackend.model.entity;

import lombok.*;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AcademicYear {
    private UUID academicYearId;
    private String name;
    private Long generation;
    private String status;
    private Date startDate;
    private Date endDate;
    private String version;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
