package org.hrdroom.hrdroombackend.utils;

public interface ValidationUtils {

    interface Regex{
        String STRONG_PASSWORD = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
        String STRING_14_CHARS = "^\\s*[a-zA-Z]{1,14}\\s*$";
        String ASSESSMENT_TYPE = "^(ASSIGNMENT|PRACTICE|HOMEWORK|MINI_PROJECT)$";
        String GRADING_RUBRIC = "^([^:]+:\\d+;)+$";
        String OTP_ACTION = "^(REGISTRATION|FORGOT_PASSWORD)+$";
        String URL = "^https?:\\/\\/(?:www\\.)?[-a-zA-Z0-9@:%._+~#=]{1,256}\\.[a-zA-Z0-9()]{1,6}\\b(?:[-a-zA-Z0-9()@:%_+.~#?&/=]*)$";
        String BIRTHDATE = "^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12][0-9]|3[01])$";
    }

    interface Messages {
        String IS_REQUIRED = " is required";
        String STRONG_PASSWORD = " must be at least 8 characters long and include at least one uppercase letter, one lowercase letter, one number, and one special character.";
        String FORMAT_IS_INVALID = " format is invalid";
        String STRING_14_CHARS = " must contain only letters, and be between 2 and 15 characters";
        String BIRTHDATE_FORMAT = " must be in YYYY-MM-DD format";
    }
}
