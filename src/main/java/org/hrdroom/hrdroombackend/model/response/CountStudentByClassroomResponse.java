package org.hrdroom.hrdroombackend.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CountStudentByClassroomResponse {
    private UUID classroomId;
    private Long count;
}
