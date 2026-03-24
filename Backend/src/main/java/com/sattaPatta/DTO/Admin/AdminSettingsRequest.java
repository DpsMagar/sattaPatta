package com.sattaPatta.DTO.Admin;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AdminSettingsRequest {

    @NotBlank
    private String platformName;

    @NotBlank
    private String supportEmail;

    private boolean maintenanceMode;

    @Min(0)
    private int tokenPrice;

    @Min(0)
    private int tokensPerListing;

    @Min(0)
    private int boostCost;

    private boolean enableEsewa;
    private boolean enableKhalti;
    private boolean enableBankTransfer;

    @NotBlank
    private String defaultTimezone;

    private String contactPhonePrimary;
    private String contactPhoneSecondary;
    private String contactAddress;
    private String facebookUrl;
    private String instagramUrl;
    private String tiktokUrl;
}
