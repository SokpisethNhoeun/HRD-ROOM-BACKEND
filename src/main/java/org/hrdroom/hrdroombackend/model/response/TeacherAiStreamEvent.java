package org.hrdroom.hrdroombackend.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record TeacherAiStreamEvent(
        String type,
        String stage,
        String source,
        String generatedSql,
        Integer rowCount,
        Object payload,
        String text,
        String message
) {

    public static TeacherAiStreamEvent stage(String stage) {
        return new TeacherAiStreamEvent("stage", stage, null, null, null, null, null, null);
    }

    public static TeacherAiStreamEvent routed(String source, Object payload, String message) {
        return new TeacherAiStreamEvent("routed", null, source, null, null, payload, null, message);
    }

    public static TeacherAiStreamEvent sql(String generatedSql) {
        return new TeacherAiStreamEvent("sql", null, null, generatedSql, null, null, null, null);
    }

    public static TeacherAiStreamEvent rows(int rowCount, Object payload) {
        return new TeacherAiStreamEvent("rows", null, null, null, rowCount, payload, null, null);
    }

    public static TeacherAiStreamEvent answerToken(String text) {
        return new TeacherAiStreamEvent("answer", null, null, null, null, null, text, null);
    }

    public static TeacherAiStreamEvent done() {
        return new TeacherAiStreamEvent("done", null, null, null, null, null, null, null);
    }

    public static TeacherAiStreamEvent error(String message) {
        return new TeacherAiStreamEvent("error", null, null, null, null, null, null, message);
    }
}
