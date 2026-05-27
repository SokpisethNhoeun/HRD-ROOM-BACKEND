package org.hrdroom.hrdroombackend.service;

import org.hrdroom.hrdroombackend.model.entity.Classroom;
import org.hrdroom.hrdroombackend.model.response.ClassroomProfileResponse;

import java.util.List;
import java.util.UUID;

public interface ClassroomService {
    List<ClassroomProfileResponse> getClassrooms();
    Classroom getClassroomById(UUID id);

}
