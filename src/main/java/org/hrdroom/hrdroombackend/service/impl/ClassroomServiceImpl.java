package org.hrdroom.hrdroombackend.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hrdroom.hrdroombackend.client.ClassroomClient;
import org.hrdroom.hrdroombackend.model.entity.Classroom;
import org.hrdroom.hrdroombackend.model.response.ExternalApiResponse;
import org.hrdroom.hrdroombackend.service.ClassroomService;
import org.hrdroom.hrdroombackend.utils.RedisCacheUtils;
import org.keycloak.admin.client.Keycloak;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClassroomServiceImpl implements ClassroomService {

    private final ClassroomClient classroomClient;
    private final RedisCacheUtils redisCacheUtils;
    private final Keycloak adminClient;
    private final ObjectMapper objectMapper;
    private static final String CACHE_KEY = "CLASSROOM_KEY";
    private static final String CACHE_KEY_LIST = "CLASSROOM_LIST_KEY";
    private static final Duration CACHE_DURATION = Duration.ofHours(24);

    @Override
    public List<Classroom> getClassrooms() {
        List<Classroom> cachedData = (List<Classroom>) redisCacheUtils.get(CACHE_KEY_LIST, List.class);
        if (cachedData != null) {
            return objectMapper.convertValue(cachedData, new TypeReference<>() {
            });
        }

        try {
            String token = adminClient.tokenManager().getAccessTokenString();
            ExternalApiResponse<Map<String, Object>> response = classroomClient.getAllClassrooms("Bearer " + token);

            if (response != null && response.getSuccess() && response.getData() != null) {
                Map<String, Object> data = response.getData();
                if (data.containsKey("content")) {
                    Object content = data.get("content");
                    List<Classroom> classrooms = objectMapper.convertValue(content, new TypeReference<>() {
                    });

                    classrooms = classrooms.stream().map(classroom -> {
                     classroom.setStudentIds(Optional.of(classroom.getStudentIds()).orElse(List.of()));
                     classroom.setStudentIds(Optional.of(classroom.getStudentIds()).orElse(List.of()));
                     classroom.setTeacherIds(Optional.of(classroom.getTeacherIds()).orElse(List.of()));
                        return classroom;
                    }).toList();

                    redisCacheUtils.save(CACHE_KEY_LIST, classrooms, CACHE_DURATION);
                    return classrooms;
                }
            }
        } catch (Exception e) {
            log.error("Error fetching classrooms from external API: {}", e.getMessage());
        }
        return List.of();
    }

    @Override
    public Classroom getClassroomById(UUID id) {
        String cacheKey = CACHE_KEY + ":" + id;
        Classroom cachedData = redisCacheUtils.get(cacheKey, Classroom.class);
        if (cachedData != null) {
            return cachedData;
        }

        try {
            String token = adminClient.tokenManager().getAccessTokenString();
            ExternalApiResponse<Classroom> response = classroomClient.getClassroomById(id, "Bearer " + token);

            if (response != null && response.getSuccess() && response.getData() != null) {
                Classroom classroom = response.getData();
                redisCacheUtils.save(cacheKey, classroom, CACHE_DURATION);
                return classroom;
            }
        } catch (Exception e) {
            log.error("Error fetching classroom by id {} from external API: {}", id, e.getMessage());
        }
        return null;
    }
}
