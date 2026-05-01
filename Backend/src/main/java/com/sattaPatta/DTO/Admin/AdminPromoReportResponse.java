package com.sattaPatta.DTO.Admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminPromoReportResponse {
    private Integer totalCodes;
    private Integer activeCodes;
    private Integer totalClaims;
    private Integer totalIssuedTokens;
    private Integer totalRemainingTokens;
    private Integer totalUsedTokens;
    private Integer totalIssuedFreeListings;
    private Integer totalRemainingFreeListings;
    private Integer totalUsedFreeListings;
    private List<AdminPromoReportClaimRow> recentClaims;
}
