package com.sattaPatta.DTO.Admin;

import com.sattaPatta.Enums.PromoCodeType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminPromoReportClaimRow {
    private Long claimId;
    private String code;
    private String title;
    private PromoCodeType promoType;
    private String userName;
    private Integer claimedTokens;
    private Integer remainingTokens;
    private Integer claimedFreeListings;
    private Integer remainingFreeListings;
    private String status;
    private LocalDateTime expiresAt;
    private LocalDateTime claimedAt;
}
