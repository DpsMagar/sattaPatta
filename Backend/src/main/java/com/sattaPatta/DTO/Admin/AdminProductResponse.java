package com.sattaPatta.DTO.Admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminProductResponse {
    private Long id;
    private String title;
    private String category;
    private String gender;
    private String primaryImage;
    private String secondaryImage;
    private String seller;
    private String listingType;
    private Integer price;
    private String status;
    private LocalDateTime createdAt;
    private String verificationNotes;
    private String reviewedBy;
    private LocalDateTime reviewedAt;
    private Integer listingTokenCost;
    private Integer promoTokensUsed;
    private Integer walletTokensUsed;
    private LocalDateTime listingChargeAppliedAt;
}

