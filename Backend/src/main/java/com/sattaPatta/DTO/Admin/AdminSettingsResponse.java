package com.sattaPatta.DTO.Admin;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AdminSettingsResponse {
    private String platformName;
    private String supportEmail;
    private boolean maintenanceMode;
    private int tokenPrice;
    private int tokensPerListing;
    private int boostCost;
    private boolean enableEsewa;
    private boolean enableKhalti;
    private boolean enableBankTransfer;
    private String defaultTimezone;
    private String contactPhonePrimary;
    private String contactPhoneSecondary;
    private String contactAddress;
    private String facebookUrl;
    private String instagramUrl;
    private String tiktokUrl;
}
