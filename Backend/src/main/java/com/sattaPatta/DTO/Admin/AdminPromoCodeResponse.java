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
public class AdminPromoCodeResponse {
    private Long id;
    private String code;
    private String title;
    private String description;
    private String image;
    private PromoCodeType promoType;
    private Integer tokenValue;
    private Integer freeListingCount;
    private Integer totalQuantity;
    private Integer collectedCount;
    private Integer remainingQuantity;
    private Integer perUserLimit;
    private Boolean active;
    private LocalDateTime validFrom;
    private LocalDateTime validUntil;
    private Integer totalIssuedTokens;
    private Integer totalRemainingTokens;
    private Integer totalUsedTokens;
    private Integer totalIssuedFreeListings;
    private Integer totalRemainingFreeListings;
    private Integer totalUsedFreeListings;
    private String createdBy;
    private LocalDateTime createdAt;
}
