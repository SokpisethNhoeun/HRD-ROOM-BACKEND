package org.hrdroom.hrdroombackend.model.response;

public record TeacherSuggestionStatsResponse(
        Integer highGpaStudents,
        Integer onTimeStudents,
        Integer lateStudents,
        Integer atRiskStudents
) {
}
