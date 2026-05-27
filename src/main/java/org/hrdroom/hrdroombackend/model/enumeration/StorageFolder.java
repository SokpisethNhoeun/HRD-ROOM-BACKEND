package org.hrdroom.hrdroombackend.model.enumeration;

import lombok.Getter;

@Getter
public enum StorageFolder {
    PROFILES("profiles"),
    ASSESSMENTS("assessments"),
    SUBMISSIONS("submissions"),
    OTHERS("others");

    private final String path;

    StorageFolder(String path) {
        this.path = path;
    }
}
