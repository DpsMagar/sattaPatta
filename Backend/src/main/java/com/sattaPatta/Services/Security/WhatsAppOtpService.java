package com.sattaPatta.Services.Security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sattaPatta.Config.TwilioWhatsAppProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WhatsAppOtpService {

    private final TwilioWhatsAppProperties properties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public void sendRegistrationOtp(String phone, String code) {
        sendOtp(phone, code);
    }

    public void sendPasswordResetOtp(String phone, String code) {
        sendOtp(phone, code);
    }

    private void sendOtp(String phone, String code) {
        if (!properties.isEnabled()) {
            throw new IllegalStateException("Twilio WhatsApp OTP is not configured. Set TWILIO_WHATSAPP_ENABLED=true and Twilio credentials.");
        }
        if (properties.getAccountSid() == null || properties.getAccountSid().isBlank()
                || properties.getAuthToken() == null || properties.getAuthToken().isBlank()
                || properties.getFrom() == null || properties.getFrom().isBlank()) {
            throw new IllegalStateException("Twilio WhatsApp account SID, auth token, or sender is missing.");
        }

        sendMessage(normalizeNepalPhone(phone), code);
    }

    private void sendMessage(String recipientPhone, String code) {
        try {
            Map<String, String> form = buildMessageForm(recipientPhone, code);
            String body = form.entrySet().stream()
                    .map(entry -> encode(entry.getKey()) + "=" + encode(entry.getValue()))
                    .collect(Collectors.joining("&"));

            String url = "https://api.twilio.com/2010-04-01/Accounts/%s/Messages.json".formatted(
                    properties.getAccountSid()
            );

            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .header("Authorization", "Basic " + basicAuth())
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException("Twilio WhatsApp API returned status " + response.statusCode() + ": " + response.body());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Twilio WhatsApp OTP sending was interrupted", e);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to send Twilio WhatsApp OTP", e);
        }
    }

    private Map<String, String> buildMessageForm(String recipientPhone, String code) throws Exception {
        if (properties.getContentSid() != null && !properties.getContentSid().isBlank()) {
            return Map.of(
                    "From", properties.getFrom(),
                    "To", "whatsapp:+" + recipientPhone,
                    "ContentSid", properties.getContentSid(),
                    "ContentVariables", objectMapper.writeValueAsString(Map.of("1", code))
            );
        }

        return Map.of(
                "From", properties.getFrom(),
                "To", "whatsapp:+" + recipientPhone,
                "Body", "Your SattaPatta verification code is " + code + ". It expires in 15 minutes."
        );
    }

    private String basicAuth() {
        String credentials = properties.getAccountSid() + ":" + properties.getAuthToken();
        return Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private String normalizeNepalPhone(String phone) {
        String digits = phone == null ? "" : phone.replaceAll("\\D", "");
        if (digits.startsWith("977")) {
            return digits;
        }
        return "977" + digits;
    }
}
