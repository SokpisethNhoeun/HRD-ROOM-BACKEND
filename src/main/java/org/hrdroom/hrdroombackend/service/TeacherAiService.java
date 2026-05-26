package org.hrdroom.hrdroombackend.service;

import org.hrdroom.hrdroombackend.model.response.TeacherAiQueryResponse;
import org.hrdroom.hrdroombackend.model.response.TeacherAiStreamEvent;
import reactor.core.publisher.Flux;

import java.util.List;

public interface TeacherAiService {

    TeacherAiQueryResponse ask(String question);

    Flux<TeacherAiStreamEvent> askStreaming(String question);

    List<String> suggestedQuestions();
}
