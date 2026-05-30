package com.sattaPatta.DTO.External;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExternalOtpMailRequest {

    @NotBlank(message = "Recipient email is required")
    @Email(message = "Enter a valid recipient email address")
    @Size(max = 160, message = "Recipient email must be 160 characters or less")
    private String toEmail;

    @NotBlank(message = "OTP is required")
    @Size(min = 4, max = 12, message = "OTP must be between 4 and 12 characters")
    @Pattern(regexp = "^[A-Za-z0-9-]+$", message = "OTP can only contain letters, numbers, and hyphens")
    private String otp;

    @Size(max = 80, message = "Recipient name must be 80 characters or less")
    private String recipientName;

    @Size(max = 80, message = "Application name must be 80 characters or less")
    private String applicationName;

    @Min(value = 1, message = "Expiry must be at least 1 minute")
    @Max(value = 60, message = "Expiry must be 60 minutes or less")
    private Integer expiresInMinutes = 10;
}
