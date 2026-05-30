package com.sattaPatta.Services;

import com.sattaPatta.DTO.Contact.ContactMessageRequest;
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
public class ContactMailService {

    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Value("${app.mail.from:}")
    private String appMailFrom;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    public String getConfiguredContactEmail() {
        if (appMailFrom != null && !appMailFrom.isBlank()) {
            return appMailFrom.trim();
        }
        return mailUsername == null ? "" : mailUsername.trim();
    }

    public void sendContactMessage(ContactMessageRequest request) {
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        String recipient = getConfiguredContactEmail();

        if (mailSender == null || recipient.isBlank()) {
            log.warn("Contact mail send skipped because mail is not configured. replyTo={}, mailSenderConfigured={}, recipientConfigured={}",
                    maskEmail(request.getEmail()), mailSender != null, !recipient.isBlank());
            throw new IllegalStateException("Contact email is not configured.");
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(recipient);
        message.setTo(recipient);
        message.setReplyTo(request.getEmail().trim());
        message.setSubject("SattaPatta contact message from " + request.getName().trim());
        message.setText("""
                Name: %s
                Email: %s

                Message:
                %s
                """.formatted(
                request.getName().trim(),
                request.getEmail().trim(),
                request.getMessage().trim()
        ));

        try {
            log.info("Calling mail sender for contact message. to={}, replyTo={}, name={}",
                    maskEmail(recipient), maskEmail(request.getEmail()), request.getName().trim());
            mailSender.send(message);
            log.info("Contact message email sent. to={}, replyTo={}", maskEmail(recipient), maskEmail(request.getEmail()));
        } catch (Exception ex) {
            log.warn("Contact message email send failed. to={}, replyTo={}, error={}",
                    maskEmail(recipient), maskEmail(request.getEmail()), ex.getMessage(), ex);
            throw ex;
        }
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
