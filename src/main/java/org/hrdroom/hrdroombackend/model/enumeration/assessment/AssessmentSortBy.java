package org.hrdroom.hrdroombackend.model.enumeration.assessment;

import lombok.Getter;

@Getter
public enum AssessmentSortBy {
    TITLE("title"),
    ASSESSMENT_TYPE("assessment_type"),
    STATUS("status"),
    MAX_SCORE("max_score"),
    CREATED_DATE("created_at"),
    REQUIRED_DAILY_MINUTES("required_daily_minutes");

    private final String value;

    AssessmentSortBy(String value){
        this.value = value;
    }

}
