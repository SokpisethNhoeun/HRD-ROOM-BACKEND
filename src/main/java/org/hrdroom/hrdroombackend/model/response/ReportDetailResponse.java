package org.hrdroom.hrdroombackend.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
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
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReportDetailResponse {
    private UUID reportId;
    private String reportName;
    private ReportType reportType;
    private String displayType;
    private Instant startDate;
    private Instant endDate;
    private Instant generatedAt;
    private List<UUID> selectedSubjectIds;
    private Object reportData;
}
