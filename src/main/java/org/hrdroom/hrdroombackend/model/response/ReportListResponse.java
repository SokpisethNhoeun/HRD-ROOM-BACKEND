package org.hrdroom.hrdroombackend.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReportListResponse {
    private ReportSummaryResponse summary;
    private List<ReportListItemResponse> reports;
    private long totalElements;
    private int page;
    private int size;
    private int totalPages;
}
