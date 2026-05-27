package org.hrdroom.hrdroombackend.utils;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UsernameGeneratorUtil {
    public static String generateUsername(String _firstName, String _lastName) {
        String firstName = _firstName.trim().toLowerCase();
        String lastName = _lastName.trim().toLowerCase();

        String uniqueDigits = UUID.randomUUID()
                .toString()
                .replaceAll("[^0-9]", "");

        if (uniqueDigits.length() < 4) {
            uniqueDigits = String.valueOf(System.currentTimeMillis());
        }

        return lastName + firstName + uniqueDigits.substring(0, 4);
    }
}
