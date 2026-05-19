package com.sattaPatta.Services;

import com.sattaPatta.DTO.Contact.ContactMessageRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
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

        mailSender.send(message);
    }
}
