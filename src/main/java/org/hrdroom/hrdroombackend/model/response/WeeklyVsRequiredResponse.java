package org.hrdroom.hrdroombackend.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WeeklyVsRequiredResponse {
    private String title;
    private String xLabel;
    private String yLabel;
    private List<LegendItemResponse> legend;
    private List<WeeklyVsRequiredPointResponse> data;
}
