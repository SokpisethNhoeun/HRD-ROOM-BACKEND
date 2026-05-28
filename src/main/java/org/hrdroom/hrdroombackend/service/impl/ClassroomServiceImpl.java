package org.hrdroom.hrdroombackend.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hrdroom.hrdroombackend.client.ClassroomClient;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.exception.UnAuthorizedAccessException;
import org.hrdroom.hrdroombackend.mapper.ClassroomMapper;
import org.hrdroom.hrdroombackend.model.entity.Classroom;
import org.hrdroom.hrdroombackend.model.response.ClassroomProfileResponse;
import org.hrdroom.hrdroombackend.model.response.CountStudentByClassroomResponse;
import org.hrdroom.hrdroombackend.model.response.ExternalApiResponse;
import org.hrdroom.hrdroombackend.service.ClassroomService;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.keycloak.admin.client.Keycloak;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClassroomServiceImpl implements ClassroomService {

    private final ClassroomClient classroomClient;
    private final Keycloak adminClient;
    private final ObjectMapper objectMapper;
    private final ClassroomMapper classroomMapper;
    private final UserAuthenticated userAuthenticated;

    @Override
    @Cacheable(value = "classrooms", unless = "#result == null")
    public List<ClassroomProfileResponse> getClassrooms() {
        try {
            String token = adminClient.tokenManager().getAccessTokenString();
            ExternalApiResponse<Map<String, Object>> response = classroomClient.getAllClassrooms("Bearer " + token);

            if (response != null && response.getSuccess() && response.getData() != null) {
                Map<String, Object> data = response.getData();
                if (data.containsKey("content")) {
                    Object content = data.get("content");
                    List<Classroom> classrooms = objectMapper.convertValue(content, new TypeReference<>() {});

                    classrooms = classrooms.stream().map(classroom -> {
                        classroom.setStudentIds(Optional.ofNullable(classroom.getStudentIds()).orElse(List.of()));
                        classroom.setTeacherIds(Optional.ofNullable(classroom.getTeacherIds()).orElse(List.of()));
                        classroom.setSubjectIds(Optional.ofNullable(classroom.getSubjectIds()).orElse(List.of()));
                        return classroom;
                    }).toList();

                    return classroomMapper.toClassroomProfileResponseList(classrooms);
                }
            }
        } catch (Exception e) {
            log.error("Error fetching classrooms from external API: {}", e.getMessage());
            throw new RuntimeException(e);
        }
        return List.of();
    }

    @Override
    @Cacheable(value = "classroom", key = "#id", condition = "#id != null", unless = "#result == null")
    public Classroom getClassroomById(UUID id) {
        if (id == null) {
            return null;
        }
        try {
            String token = adminClient.tokenManager().getAccessTokenString();
            ExternalApiResponse<Classroom> response = classroomClient.getClassroomById(id, "Bearer " + token);

            if (response != null && response.getSuccess() && response.getData() != null) {
                return response.getData();
            }
        }
        catch (FeignException.Unauthorized unauthorized) {
            throw new UnAuthorizedAccessException(unauthorized.getMessage());
        }
        catch (FeignException.NotFound notFound) {
            throw new ResourceNotFoundException("Classroom not found with id: " + id);
        }
        catch (Exception e) {
            log.error("Error fetching classroom by id {} from external API: {}", id, e.getMessage());
        }
        return null;
    }


    @Cacheable(value = "studentByclassroom", unless = "#result == null")
    @Override
    public List<CountStudentByClassroomResponse> countStudentsByClassroom() {

        String token = adminClient.tokenManager().getAccessToken().getToken();

        ExternalApiResponse<List<CountStudentByClassroomResponse>> classrooms = classroomClient.countStudentsByClassroom("Bearer " + token);

        if(classrooms.getSuccess() && classrooms.getData() != null) {
            return classrooms.getData();
        }

        return List.of();
    }

    @Override
    public List<ClassroomProfileResponse> getTaughtClassrooms() {

        try {
            String token = userAuthenticated.getUserToken();
            ExternalApiResponse<Map<String, Object>> response = classroomClient.getTaughtClassrooms("Bearer " + token);

            if (response != null && response.getSuccess() && response.getData() != null) {
                Map<String, Object> data = response.getData();
                if (data.containsKey("content")) {
                    Object content = data.get("content");
                    List<Classroom> classrooms = objectMapper.convertValue(content, new TypeReference<>() {});

                    classrooms = classrooms.stream().map(classroom -> {
                        classroom.setStudentIds(Optional.ofNullable(classroom.getStudentIds()).orElse(List.of()));
                        classroom.setTeacherIds(Optional.ofNullable(classroom.getTeacherIds()).orElse(List.of()));
                        classroom.setSubjectIds(Optional.ofNullable(classroom.getSubjectIds()).orElse(List.of()));
                        return classroom;
                    }).toList();

                    return classroomMapper.toClassroomProfileResponseList(classrooms);
                }
            }
        } catch (Exception e) {
            log.error("Error fetching classrooms from external API: {}", e.getMessage());
            throw new RuntimeException(e);
        }
        return List.of();
    }
}
