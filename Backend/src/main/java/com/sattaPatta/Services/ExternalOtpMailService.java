package com.sattaPatta.Services;

import com.sattaPatta.DTO.External.ExternalOtpMailRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExternalOtpMailService {

    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Value("${external.otp-mail.api-key:}")
    private String configuredApiKey;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Value("${app.mail.from:}")
    private String mailFrom;

    public void sendOtp(String providedApiKey, ExternalOtpMailRequest request) {
        verifyApiKey(providedApiKey);

        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        String fromAddress = resolveFromAddress();

        if (mailSender == null || fromAddress.isBlank()) {
            log.warn("External OTP email send skipped because mail is not configured. recipient={}, mailSenderConfigured={}, fromConfigured={}",
                    maskEmail(request.getToEmail()), mailSender != null, !fromAddress.isBlank());
            throw new IllegalStateException("Email sending is not configured.");
        }

        String appName = defaultIfBlank(request.getApplicationName(), "SattaPatta");
        String recipientName = defaultIfBlank(request.getRecipientName(), "there");
        int expiryMinutes = request.getExpiresInMinutes() == null ? 10 : request.getExpiresInMinutes();

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(request.getToEmail().trim());
        message.setSubject(appName + " OTP verification code");
        message.setText("""
                Hi %s,

                Your %s verification code is:

                %s

                This code expires in %d minutes.

                If you did not request this code, you can ignore this email.
                """.formatted(recipientName, appName, request.getOtp().trim(), expiryMinutes));

        try {
            log.info("Calling mail sender for external OTP email. recipient={}, appName={}",
                    maskEmail(request.getToEmail()), appName);
            mailSender.send(message);
            log.info("External OTP email sent. recipient={}", maskEmail(request.getToEmail()));
        } catch (Exception ex) {
            log.warn("External OTP email send failed. recipient={}, error={}",
                    maskEmail(request.getToEmail()), ex.getMessage(), ex);
            throw ex;
        }
    }

    private void verifyApiKey(String providedApiKey) {
        if (configuredApiKey == null || configuredApiKey.isBlank()) {
            throw new IllegalStateException("External OTP mail API key is not configured.");
        }

        if (providedApiKey == null || providedApiKey.isBlank()
                || !constantTimeEquals(configuredApiKey.trim(), providedApiKey.trim())) {
            throw new SecurityException("Invalid external mail API key.");
        }
    }

    private boolean constantTimeEquals(String expected, String actual) {
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                actual.getBytes(StandardCharsets.UTF_8)
        );
    }

    private String resolveFromAddress() {
        if (mailFrom != null && !mailFrom.isBlank()) {
            return mailFrom.trim();
        }
        return mailUsername == null ? "" : mailUsername.trim();
    }

    private String defaultIfBlank(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value.trim();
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
