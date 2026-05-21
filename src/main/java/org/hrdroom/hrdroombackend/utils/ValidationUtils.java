package org.hrdroom.hrdroombackend.utils;

public interface ValidationUtils {

    interface Regex{
        String STRONG_PASSWORD = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
        String STRING_14_CHARS = "^[A-Z][a-zA-Z]{1,14}$";
        String GENDER = "^(male|female|FEMALE|MALE)$";
        String ASSESSMENT_TYPE = "^(ASSIGNMENT|PRACTICE|HOMEWORK|MINI_PROJECT)$";
        String GRADING_RUBRIC = "^([^:]+:\\d+;)+$";
    }

    interface Messages {
        String IS_REQUIRED = " is required";
        String STRONG_PASSWORD = " must be at least 8 characters long and include at least one uppercase letter, one lowercase letter, one number, and one special character.";

        String FORMAT_IS_INVALID = " format is invalid";

        String STRING_14_CHARS = " must start with a capital letter, contain only letters, and be between 2 and 15 characters";
    }
}
