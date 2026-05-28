package org.hrdroom.hrdroombackend.client;

import org.hrdroom.hrdroombackend.model.entity.AcademicYear;
import org.hrdroom.hrdroombackend.model.response.ExternalApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.UUID;

@FeignClient(url = "${external.api.base-url}", name = "academicYear")
public interface AcademicYearClient {
    @GetMapping("/academic-years/active")
    ExternalApiResponse<AcademicYear> getActiveAcademicYear(@RequestHeader("Authorization") String bearerToken);

    @GetMapping("academic-years/{academicYearId}")
    ExternalApiResponse<AcademicYear> getAcademicYearById(
            @RequestHeader("Authorization") String bearerToken,
            @PathVariable("academicYearId") UUID academicYearId
    );

}
