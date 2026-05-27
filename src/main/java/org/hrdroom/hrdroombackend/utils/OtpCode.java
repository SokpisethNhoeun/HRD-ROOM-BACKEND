package org.hrdroom.hrdroombackend.utils;

import java.security.SecureRandom;

public class OtpCode {
    public static String generate(){
        SecureRandom random = new SecureRandom();
        int number = random.nextInt(900000) + 100000;
        return String.valueOf(number);
    }
}
