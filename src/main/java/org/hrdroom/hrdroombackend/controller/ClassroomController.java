package org.hrdroom.hrdroombackend.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.model.entity.Classroom;
import org.hrdroom.hrdroombackend.model.response.ApiResponse;
import org.hrdroom.hrdroombackend.model.response.ClassroomProfileResponse;
import org.hrdroom.hrdroombackend.service.ClassroomService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/classrooms")
@RequiredArgsConstructor
public class ClassroomController {

    private final ClassroomService classroomService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ClassroomProfileResponse>>> getAllClassrooms(){
        return ResponseEntity.ok(ApiResponse.success("Classrooms retrieved successfully", classroomService.getClassrooms()));
    }

    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/{classroomId}")
    public ResponseEntity<ApiResponse<Classroom>> getClassroomById(@PathVariable UUID classroomId){
        return ResponseEntity.ok(ApiResponse.success("Classrooms retrieved successfully", classroomService.getClassroomById(classroomId)));
    }
}
