package com.sattaPatta.Config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "esewa")
@Getter
@Setter
public class EsewaProperties {

    private boolean enabled = true;
    private String productCode = "EPAYTEST";
    private String secretKey = "8gBm/:&EnhH.1/q";
    private String formUrl = "https://rc-epay.esewa.com.np/api/epay/main/v2/form";
    private String statusUrl = "https://rc.esewa.com.np/api/epay/transaction/status/";
    private String baseUrl = "http://localhost:8080";
}
