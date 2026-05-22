package org.hrdroom.hrdroombackend.model.response;

public record TeacherAiQueryResponse(
        String question,
        String source,
        String generatedSql,
        Integer rowCount,
        Object payload,
        String answer
) {
}
