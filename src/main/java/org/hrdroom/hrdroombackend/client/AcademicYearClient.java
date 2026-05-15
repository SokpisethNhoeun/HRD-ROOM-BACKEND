package org.hrdroom.hrdroombackend.client;

import org.hrdroom.hrdroombackend.model.entity.AcademicYear;
import org.hrdroom.hrdroombackend.model.response.ActiveAcademicYearResponse;
import org.hrdroom.hrdroombackend.model.response.ExternalApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(url = "${external.api.base-url}", name = "academicYear")
public interface AcademicYearClient {
    @GetMapping("/academic-years/active")
    ExternalApiResponse<AcademicYear> getActiveAcademicYear(@RequestHeader("Authorization") String bearerToken);
}
