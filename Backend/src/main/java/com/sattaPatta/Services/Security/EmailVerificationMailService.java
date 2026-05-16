package com.sattaPatta.Services.Security;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailVerificationMailService {

    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Value("${app.mail.from:}")
    private String mailFrom;

    public void sendVerificationEmail(String toEmail, String username, String verificationLink) {
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        String fromAddress = resolveFromAddress();

        if (mailSender == null || fromAddress.isBlank()) {
            throw new IllegalStateException("Email sending is not configured. Set MAIL_USERNAME and MAIL_PASSWORD.");
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(toEmail);
        message.setSubject("Verify your SattaPatta account");
        message.setText("""
                Hi %s,

                Please verify your SattaPatta account by opening this link:

                %s

                This link expires in 24 hours.

                If you did not create this account, you can ignore this email.
                """.formatted(username, verificationLink));

        mailSender.send(message);
    }

    private String resolveFromAddress() {
        if (mailFrom != null && !mailFrom.isBlank()) {
            return mailFrom;
        }
        return mailUsername == null ? "" : mailUsername;
    }
}
