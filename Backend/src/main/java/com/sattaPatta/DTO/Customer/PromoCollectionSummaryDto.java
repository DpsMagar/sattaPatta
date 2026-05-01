package com.sattaPatta.DTO.Customer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromoCollectionSummaryDto {
    private Integer walletTokens;
    private Integer promoTokens;
    private Integer usableTokens;
    private Integer tokensPerListing;
    private Integer expectedPromoApplied;
    private Integer expectedWalletApplied;
    private List<PromoClaimViewDto> claims;
}
