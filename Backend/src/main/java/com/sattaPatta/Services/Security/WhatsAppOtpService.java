package com.sattaPatta.Services.Security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sattaPatta.Config.TwilioWhatsAppProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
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
            log.warn("WhatsApp OTP send skipped because Twilio WhatsApp is disabled. recipient={}", maskPhone(phone));
            throw new IllegalStateException("Twilio WhatsApp OTP is not configured. Set TWILIO_WHATSAPP_ENABLED=true and Twilio credentials.");
        }
        if (properties.getAccountSid() == null || properties.getAccountSid().isBlank()
                || properties.getAuthToken() == null || properties.getAuthToken().isBlank()
                || properties.getFrom() == null || properties.getFrom().isBlank()) {
            log.warn("WhatsApp OTP send skipped because Twilio WhatsApp credentials are incomplete. recipient={}, accountSidConfigured={}, authTokenConfigured={}, fromConfigured={}",
                    maskPhone(phone),
                    properties.getAccountSid() != null && !properties.getAccountSid().isBlank(),
                    properties.getAuthToken() != null && !properties.getAuthToken().isBlank(),
                    properties.getFrom() != null && !properties.getFrom().isBlank());
            throw new IllegalStateException("Twilio WhatsApp account SID, auth token, or sender is missing.");
        }

        sendMessage(normalizeNepalPhone(phone), code);
    }

    private void sendMessage(String recipientPhone, String code) {
        String maskedRecipient = maskPhone(recipientPhone);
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

            log.info("Calling Twilio WhatsApp API for OTP. recipient={}, from={}, contentTemplate={}",
                    maskedRecipient, properties.getFrom(), form.containsKey("ContentSid"));
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.warn("Twilio WhatsApp API failed. recipient={}, status={}, body={}",
                        maskedRecipient, response.statusCode(), truncate(response.body()));
                throw new IllegalStateException("Twilio WhatsApp API returned status " + response.statusCode() + ": " + response.body());
            }
            TwilioMessageLog messageLog = parseMessageLog(response.body());
            log.info("Twilio WhatsApp OTP accepted. recipient={}, httpStatus={}, messageSid={}, messageStatus={}",
                    maskedRecipient, response.statusCode(), messageLog.sid(), messageLog.status());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Twilio WhatsApp OTP send interrupted. recipient={}", maskedRecipient, e);
            throw new IllegalStateException("Twilio WhatsApp OTP sending was interrupted", e);
        } catch (Exception e) {
            log.warn("Twilio WhatsApp OTP send failed. recipient={}, error={}", maskedRecipient, e.getMessage(), e);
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

    private String maskPhone(String phone) {
        String digits = phone == null ? "" : phone.replaceAll("\\D", "");
        if (digits.length() <= 4) {
            return "****";
        }
        return "****" + digits.substring(digits.length() - 4);
    }

    private String truncate(String value) {
        if (value == null) {
            return "";
        }
        return value.length() <= 300 ? value : value.substring(0, 300) + "...";
    }

    @SuppressWarnings("unchecked")
    private TwilioMessageLog parseMessageLog(String responseBody) {
        try {
            Map<String, Object> response = objectMapper.readValue(responseBody, Map.class);
            return new TwilioMessageLog(
                    String.valueOf(response.getOrDefault("sid", "")),
                    String.valueOf(response.getOrDefault("status", ""))
            );
        } catch (Exception ex) {
            return new TwilioMessageLog("", "");
        }
    }

    private record TwilioMessageLog(String sid, String status) {
    }
}
