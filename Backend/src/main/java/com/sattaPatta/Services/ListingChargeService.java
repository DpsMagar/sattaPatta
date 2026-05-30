package com.sattaPatta.Services;

import com.sattaPatta.Enums.PromoClaimStatus;
import com.sattaPatta.Enums.PromoCodeType;
import com.sattaPatta.Enums.Role;
import com.sattaPatta.Models.Item;
import com.sattaPatta.Models.PlatformSettings;
import com.sattaPatta.Models.PromoClaim;
import com.sattaPatta.Models.PromoUsage;
import com.sattaPatta.Models.TokenTransaction;
import com.sattaPatta.Models.TokenWallet;
import com.sattaPatta.Models.User;
import com.sattaPatta.Repositories.PlatformSettingsRepository;
import com.sattaPatta.Repositories.PromoClaimRepository;
import com.sattaPatta.Repositories.PromoUsageRepository;
import com.sattaPatta.Repositories.TokenTransactionRepository;
import com.sattaPatta.Repositories.TokenWalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ListingChargeService {

    private final PlatformSettingsRepository platformSettingsRepository;
    private final PromoClaimRepository promoClaimRepository;
    private final PromoUsageRepository promoUsageRepository;
    private final TokenWalletRepository tokenWalletRepository;
    private final TokenTransactionRepository tokenTransactionRepository;

    @Transactional
    public void applyApprovalCharge(Item item) {
        if (item.getListingChargeAppliedAt() != null) {
            return;
        }

        User owner = item.getUser();
        if (owner == null) {
            throw new IllegalStateException("Listing owner could not be resolved.");
        }
        if (owner.getRole() == Role.ADMIN || owner.getRole() == Role.SUPER_ADMIN) {
            item.setListingTokenCost(0);
            item.setPromoTokensUsed(0);
            item.setWalletTokensUsed(0);
            item.setFreeListingsUsed(0);
            item.setListingChargeAppliedAt(LocalDateTime.now());
            return;
        }
        if (item.getItemType() == com.sattaPatta.Enums.ItemType.RECYCLE) {
            item.setListingTokenCost(0);
            item.setPromoTokensUsed(0);
            item.setWalletTokensUsed(0);
            item.setFreeListingsUsed(0);
            item.setSelectedPromoClaim(null);
            item.setListingChargeAppliedAt(LocalDateTime.now());
            return;
        }

        int requiredTokens = Math.max(loadSettings().getTokensPerListing(), 0);
        if (requiredTokens == 0) {
            item.setListingTokenCost(0);
            item.setPromoTokensUsed(0);
            item.setWalletTokensUsed(0);
            item.setFreeListingsUsed(0);
            item.setListingChargeAppliedAt(LocalDateTime.now());
            return;
        }

        expireClaimsIfNeeded();

        TokenWallet wallet = tokenWalletRepository.findByUser(owner)
                .orElseGet(() -> tokenWalletRepository.save(TokenWallet.builder()
                        .user(owner)
                        .balance(0)
                        .build()));

        int walletBalance = Math.max(wallet.getBalance(), 0);
        PromoClaim freeListingClaim = resolveAutoFreeListingClaim(owner);
        if (freeListingClaim != null) {
            applyFreeListingCharge(owner, item, freeListingClaim, requiredTokens);
            return;
        }

        if (walletBalance < requiredTokens) {
            throw new IllegalStateException("User does not have enough wallet tokens to publish this listing.");
        }

        wallet.setBalance(walletBalance - requiredTokens);
        tokenWalletRepository.save(wallet);
        tokenTransactionRepository.save(TokenTransaction.builder()
                .user(owner)
                .tokensChanged(-requiredTokens)
                .reason("LISTING_TOKEN_DEBIT")
                .build());

        item.setListingTokenCost(requiredTokens);
        item.setPromoTokensUsed(0);
        item.setWalletTokensUsed(requiredTokens);
        item.setFreeListingsUsed(0);
        item.setSelectedPromoClaim(freeListingClaim);
        item.setListingChargeAppliedAt(LocalDateTime.now());
    }

    private PromoClaim resolveAutoFreeListingClaim(User owner) {
        return promoClaimRepository.findConsumableClaims(owner, PromoClaimStatus.ACTIVE, LocalDateTime.now()).stream()
                .filter(this::isFreeListingClaim)
                .findFirst()
                .orElse(null);
    }

    private void applyFreeListingCharge(User owner, Item item, PromoClaim claim, int requiredTokens) {
        if (claim.getRemainingFreeListings() <= 0) {
            throw new IllegalStateException("Collected free-listing promo is no longer available.");
        }

        claim.setRemainingFreeListings(claim.getRemainingFreeListings() - 1);
        if (claim.getRemainingFreeListings() == 0 && claim.getRemainingTokens() == 0) {
            claim.setStatus(PromoClaimStatus.USED);
        }
        promoClaimRepository.save(claim);
        promoUsageRepository.save(PromoUsage.builder()
                .promoClaim(claim)
                .item(item)
                .tokensUsed(0)
                .freeListingsUsed(1)
                .build());

        tokenTransactionRepository.save(TokenTransaction.builder()
                .user(owner)
                .tokensChanged(0)
                .reason("FREE_LISTING_PROMO_APPLIED")
                .build());

        item.setListingTokenCost(requiredTokens);
        item.setPromoTokensUsed(0);
        item.setWalletTokensUsed(0);
        item.setFreeListingsUsed(1);
        item.setSelectedPromoClaim(claim);
        item.setListingChargeAppliedAt(LocalDateTime.now());
    }

    private void expireClaimsIfNeeded() {
        LocalDateTime now = LocalDateTime.now();
        for (PromoClaim claim : promoClaimRepository.findExpiredActiveClaims(PromoClaimStatus.ACTIVE, now)) {
            claim.setStatus(PromoClaimStatus.EXPIRED);
            promoClaimRepository.save(claim);
        }
    }

    private PlatformSettings loadSettings() {
        return platformSettingsRepository.findTopByOrderByIdAsc()
                .orElseGet(() -> PlatformSettings.builder()
                        .tokenPrice(100)
                        .tokensPerListing(1)
                        .boostCost(2)
                        .build());
    }

    private PromoCodeType resolvePromoType(PromoClaim claim) {
        return claim.getPromoCode() != null && claim.getPromoCode().getPromoType() != null
                ? claim.getPromoCode().getPromoType()
                : PromoCodeType.TOKEN_CREDIT;
    }

    private boolean isFreeListingClaim(PromoClaim claim) {
        return resolvePromoType(claim) == PromoCodeType.FREE_LISTING && claim.getRemainingFreeListings() > 0;
    }
}
