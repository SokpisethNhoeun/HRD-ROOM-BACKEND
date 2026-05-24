package org.hrdroom.hrdroombackend.service;

import org.hrdroom.hrdroombackend.model.response.TeacherAiQueryResponse;

import java.util.Optional;

public interface QuestionRouter {

    Optional<TeacherAiQueryResponse> tryRoute(String question);
}
