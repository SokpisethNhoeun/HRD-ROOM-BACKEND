package org.hrdroom.hrdroombackend.client;

import org.hrdroom.hrdroombackend.model.entity.Classroom;
import org.hrdroom.hrdroombackend.model.response.CountStudentByClassroomResponse;
import org.hrdroom.hrdroombackend.model.response.ExternalApiResponse;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@FeignClient(url = "${external.api.base-url}", name = "classroom")
public interface ClassroomClient {

    @GetMapping("/classrooms")
    ExternalApiResponse<Map<String, Object>> getAllClassrooms(@RequestHeader(HttpHeaders.AUTHORIZATION) String token);

    @GetMapping("/classrooms/{classroomId}")
    ExternalApiResponse<Classroom> getClassroomById(@PathVariable UUID classroomId, @RequestHeader(HttpHeaders.AUTHORIZATION) String token);

    @PostMapping("/classrooms/{classroomId}/assign-subject")
    ExternalApiResponse<Map<String, Object>> assignSubjectToClassroom(
            @PathVariable UUID classroomId, @RequestParam UUID subjectId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token);

    @PostMapping("/classrooms/{classroomId}/assign-students")
    ExternalApiResponse<Map<String, Object>> assignStudentToClassroom(
            @PathVariable UUID classroomId, @RequestBody List<UUID> ids,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token);

    @GetMapping("/classrooms/{classroomId}/students")
    ExternalApiResponse<List<UserResponse>> getStudentsByClassroom(
            @PathVariable("classroomId") UUID classroomId,
            @RequestHeader("Authorization") String bearerToken
    );

    @GetMapping("/classrooms/student-counts")
    ExternalApiResponse<List<CountStudentByClassroomResponse>> countStudentsByClassroom(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String bearerToken
    );

    @GetMapping("/classrooms/my-classrooms")
    ExternalApiResponse<Map<String, Object>> getTaughtClassrooms(
            @RequestHeader(HttpHeaders.AUTHORIZATION) String bearerToken
    );
}
