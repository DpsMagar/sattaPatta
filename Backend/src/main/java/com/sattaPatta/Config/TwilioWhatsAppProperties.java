package com.sattaPatta.Config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "twilio.whatsapp")
@Getter
@Setter
public class TwilioWhatsAppProperties {

    private boolean enabled = true;
    private String accountSid = "AC8e9eb0d34e7675fbd11506668bb5fd17";
    private String authToken = "da33ec33d67cc42f323b9c4ffb335f86";
    private String from = "whatsapp:+14155238886";
    private String contentSid = "";
}
