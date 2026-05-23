package com.sattaPatta.DTO.Admin;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class AdminSettingsRequest {

    @NotBlank(message = "Platform name is required")
    private String platformName;

    @NotBlank(message = "Support email is required")
    @Email(message = "Enter a valid support email address")
    private String supportEmail;

    private boolean maintenanceMode;

    @Min(value = 0, message = "Token price cannot be negative")
    private int tokenPrice;

    @Min(value = 0, message = "Tokens per listing cannot be negative")
    private int tokensPerListing;

    @Min(value = 0, message = "Boost cost cannot be negative")
    private int boostCost;

    private boolean enableEsewa;
    private boolean enableKhalti;
    private boolean enableBankTransfer;

    @NotBlank(message = "Default timezone is required")
    private String defaultTimezone;

    @Pattern(regexp = "^(|(?:98|97|96)\\d{8})$", message = "Enter a valid primary contact phone number")
    private String contactPhonePrimary;

    @Pattern(regexp = "^(|(?:98|97|96)\\d{8})$", message = "Enter a valid secondary contact phone number")
    private String contactPhoneSecondary;
    private String contactAddress;
    private String facebookUrl;
    private String instagramUrl;
    private String tiktokUrl;
}
