package org.hrdroom.hrdroombackend.model.enumeration;

import lombok.Getter;

@Getter
public enum UserRole {

    TEACHER("teacher"),
    STUDENT("student");

    private final String value;

    UserRole(String value){
        this.value = value;
    }
}