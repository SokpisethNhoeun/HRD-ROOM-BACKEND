package org.hrdroom.hrdroombackend.utils;

import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.model.enumeration.OTP_ACTION;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MailUtils {

    private final JavaMailSender mailSender;
    public void sendMail(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);

        mailSender.send(message);
    }

    public String getOtpEmailContent(String fullName, String code, OTP_ACTION action) {

        String message = switch (action) {
            case REGISTRATION -> "Your account verification code is:";
            case FORGOT_PASSWORD -> "Your password reset code is:";
        };

        return """
            Hi, %s
            
            %s %s
            
            This code will expire in 5 minutes.
            
            If you did not request this code, please ignore this email.
            
            Thanks,
            HRDRoom Team
            """.formatted(fullName, message, code);
    }
}
