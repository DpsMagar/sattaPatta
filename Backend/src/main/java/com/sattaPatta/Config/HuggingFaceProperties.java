package com.sattaPatta.Config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "huggingface")
@Getter
@Setter
public class HuggingFaceProperties {

    private boolean enabled = false;
    private String apiKey = "";
    private String modelUrl = "";
    private String model = "";
    private int timeoutMs = 15000;
}
