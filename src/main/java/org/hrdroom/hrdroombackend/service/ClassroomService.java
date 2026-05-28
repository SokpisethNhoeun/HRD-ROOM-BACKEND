package org.hrdroom.hrdroombackend.service;

import org.hrdroom.hrdroombackend.model.entity.Classroom;
import org.hrdroom.hrdroombackend.model.response.ClassroomProfileResponse;
import org.hrdroom.hrdroombackend.model.response.CountStudentByClassroomResponse;
import org.hrdroom.hrdroombackend.model.response.ExternalApiResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;
import java.util.UUID;

public interface ClassroomService {
    List<ClassroomProfileResponse> getClassrooms();
    Classroom getClassroomById(UUID id);
    List<CountStudentByClassroomResponse> countStudentsByClassroom();

    List<ClassroomProfileResponse> getTaughtClassrooms();

}
