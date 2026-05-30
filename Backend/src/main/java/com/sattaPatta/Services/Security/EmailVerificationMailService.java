package com.sattaPatta.Services.Security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailVerificationMailService {

    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Value("${app.mail.from:}")
    private String mailFrom;

    public void sendVerificationEmail(String toEmail, String username, String verificationCode) {
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        String fromAddress = resolveFromAddress();

        if (mailSender == null || fromAddress.isBlank()) {
            log.warn("Email verification send skipped because mail is not configured. recipient={}, mailSenderConfigured={}, fromConfigured={}",
                    maskEmail(toEmail), mailSender != null, !fromAddress.isBlank());
            throw new IllegalStateException("Email sending is not configured. Set MAIL_USERNAME and MAIL_PASSWORD.");
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(toEmail);
        message.setSubject("Verify your SattaPatta account");
        message.setText("""
                Hi %s,

                Your SattaPatta verification code is:

                %s

                This code expires in 15 minutes.

                If you did not create this account, you can ignore this email.
                """.formatted(username, verificationCode));

        try {
            log.info("Calling mail sender for email verification. recipient={}, from={}", maskEmail(toEmail), fromAddress);
            mailSender.send(message);
            log.info("Email verification message sent. recipient={}", maskEmail(toEmail));
        } catch (Exception ex) {
            log.warn("Email verification send failed. recipient={}, error={}", maskEmail(toEmail), ex.getMessage(), ex);
            throw ex;
        }
    }

    private String resolveFromAddress() {
        if (mailFrom != null && !mailFrom.isBlank()) {
            return mailFrom;
        }
        return mailUsername == null ? "" : mailUsername;
    }

    private String maskEmail(String email) {
        if (email == null || email.isBlank() || !email.contains("@")) {
            return "***";
        }
        String[] parts = email.trim().split("@", 2);
        String local = parts[0];
        String domain = parts[1];
        String visibleLocal = local.length() <= 2 ? local.substring(0, 1) : local.substring(0, 2);
        return visibleLocal + "***@" + domain;
    }
}
