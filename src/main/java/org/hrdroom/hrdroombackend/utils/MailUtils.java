package org.hrdroom.hrdroombackend.utils;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Component
@RequiredArgsConstructor
@Slf4j
public class MailUtils {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    public void sendMail(String to, String subject, String fullName, String code)  {
        try{
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            Context context = new Context();
            context.setVariable("userName", fullName);
            context.setVariable("otpCode", code);
            context.setVariable("expiryMinutes", 5);

            String html = templateEngine.process("mail/email-otp", context);

            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);

            ClassPathResource logo = new ClassPathResource("static/Logo-GrowthyFlow.png");
            helper.addInline("logo", logo);

            mailSender.send(message);
        } catch(Exception e){
            log.error("Error sending mail : " + e.getMessage());
        }
    }
}
