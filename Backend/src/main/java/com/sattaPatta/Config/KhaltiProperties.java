package com.sattaPatta.Config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "khalti")
@Getter
@Setter
public class KhaltiProperties {

    private String secretKey = "";
    private String initiateUrl = "https://dev.khalti.com/api/v2/epayment/initiate/";
    private String lookupUrl = "https://dev.khalti.com/api/v2/epayment/lookup/";
    private String baseUrl = "http://localhost:8080";
    private String websiteUrl = "http://localhost:8080";
}
