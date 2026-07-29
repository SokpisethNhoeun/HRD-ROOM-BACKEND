package org.hrdroom.hrdroombackend.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hrdroom.hrdroombackend.client.AcademicYearClient;
import org.hrdroom.hrdroombackend.model.entity.AcademicYear;
import org.hrdroom.hrdroombackend.model.response.ExternalApiResponse;
import org.hrdroom.hrdroombackend.service.AcademicYearService;
import org.keycloak.admin.client.Keycloak;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AcademicYearServiceImpl implements AcademicYearService {

    private final AcademicYearClient academicYearClient;
    private final Keycloak adminClient;

    @Override
    public AcademicYear getActiveAcademicYear() {
        try {

            String token = adminClient.tokenManager().getAccessTokenString();

            ExternalApiResponse<AcademicYear> response = academicYearClient.getActiveAcademicYear("Bearer " + token);

            if (response != null && response.getSuccess() && response.getData() != null) {
                return response.getData();
            }
        } catch (Exception e) {
            log.error("Error fetching active academic year from external API: {}", e.getMessage());
            throw new RuntimeException(e);
        }

        log.error("Failed to fetch active academic year from external API");
        return null;
    }

    @Override
    public AcademicYear getAcademicYearId(UUID classroomId) {
        try {

            String token = adminClient.tokenManager().getAccessTokenString();

            ExternalApiResponse<AcademicYear> response = academicYearClient.getAcademicYearById("Bearer " + token, classroomId);

            if (response != null && response.getSuccess() && response.getData() != null) {
                return response.getData();
            }
        } catch (Exception e) {
            log.error("Error fetching active academic year from external API: {}", e.getMessage());
            throw new RuntimeException(e);
        }

        log.error("Failed to fetch active academic year from external API");
        return null;
    }
}
