package com.sattaPatta.Config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "minio")
public class MinioStorageProperties {
    private String endpoint;
    private String publicEndpoint;
    private String accessKey;
    private String secretKey;
    private String bucket;
    private String region = "us-east-1";
    private int presignedExpirySeconds = 3600;

    public String effectivePublicEndpoint() {
        if (publicEndpoint == null || publicEndpoint.isBlank()) {
            return endpoint;
        }
        return publicEndpoint;
    }
}
