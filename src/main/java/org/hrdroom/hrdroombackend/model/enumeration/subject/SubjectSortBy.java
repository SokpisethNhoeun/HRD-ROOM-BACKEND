package org.hrdroom.hrdroombackend.model.enumeration.subject;

import lombok.Getter;

@Getter
public enum SubjectSortBy {
    NAME("subject_name"),
    CREATED_DATE("created_at"),
    LAST_MODIFIED_DATE("updated_at");

    private final String value;

    SubjectSortBy(String value) { this.value = value; }
}
