package org.hrdroom.hrdroombackend.utils;

import org.hrdroom.hrdroombackend.exception.ValidationException;
import org.hrdroom.hrdroombackend.model.response.ErrorDetails;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BirthdateValidator {
    public static void validate(LocalDate birthDate, int atLeast, int atMost) {

        List<ErrorDetails> fieldErrors = new ArrayList<>();

        int age = Period.between(birthDate, LocalDate.now()).getYears();

        if (age < atLeast || age >= atMost) {
            fieldErrors.add(ErrorDetails.builder()
                    .field("birthdate")
                    .reason("INVALID_AGE")
                    .message("User age must be at least %s and less than %s years old".formatted(atLeast, atMost))
                    .allowedValues(null)
                    .build());

            throw new ValidationException("User age must be at least %s and less than %s years old".formatted(atLeast, atMost), fieldErrors);
        }
    }
}
