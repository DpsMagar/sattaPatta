package com.sattaPatta.Services;

import com.sattaPatta.Enums.PromoClaimStatus;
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
            item.setListingChargeAppliedAt(LocalDateTime.now());
            return;
        }

        int requiredTokens = Math.max(loadSettings().getTokensPerListing(), 0);
        if (requiredTokens == 0) {
            item.setListingTokenCost(0);
            item.setPromoTokensUsed(0);
            item.setWalletTokensUsed(0);
            item.setListingChargeAppliedAt(LocalDateTime.now());
            return;
        }

        expireClaimsIfNeeded();

        PromoClaim selectedPromoClaim = item.getSelectedPromoClaim();
        int promoTokensAvailable = resolveSelectedPromoTokens(owner, selectedPromoClaim);
        TokenWallet wallet = tokenWalletRepository.findByUser(owner)
                .orElseGet(() -> tokenWalletRepository.save(TokenWallet.builder()
                        .user(owner)
                        .balance(0)
                        .build()));

        int walletBalance = Math.max(wallet.getBalance(), 0);
        if (promoTokensAvailable + walletBalance < requiredTokens) {
            throw new IllegalStateException("User does not have enough promo credit and wallet tokens to publish this listing.");
        }

        int promoToUse = Math.min(requiredTokens, promoTokensAvailable);
        int walletToUse = requiredTokens - promoToUse;

        if (promoToUse > 0) {
            consumePromoTokens(owner, item, selectedPromoClaim, promoToUse);
        }

        if (walletToUse > 0) {
            wallet.setBalance(walletBalance - walletToUse);
            tokenWalletRepository.save(wallet);
            tokenTransactionRepository.save(TokenTransaction.builder()
                    .user(owner)
                    .tokensChanged(-walletToUse)
                    .reason("LISTING_TOKEN_DEBIT")
                    .build());
        }

        item.setListingTokenCost(requiredTokens);
        item.setPromoTokensUsed(promoToUse);
        item.setWalletTokensUsed(walletToUse);
        item.setListingChargeAppliedAt(LocalDateTime.now());
    }

    private int resolveSelectedPromoTokens(User owner, PromoClaim selectedPromoClaim) {
        if (selectedPromoClaim == null) {
            return 0;
        }

        PromoClaim claim = promoClaimRepository.findById(selectedPromoClaim.getId())
                .orElseThrow(() -> new IllegalStateException("Selected promo code could not be found."));
        if (claim.getUser() == null || !claim.getUser().getId().equals(owner.getId())) {
            throw new IllegalStateException("Selected promo code does not belong to the listing owner.");
        }
        if (claim.getStatus() != PromoClaimStatus.ACTIVE || claim.getRemainingTokens() <= 0) {
            throw new IllegalStateException("Selected promo code no longer has available token credit.");
        }
        if (claim.getExpiresAt() != null && claim.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("Selected promo code has expired.");
        }
        return claim.getRemainingTokens();
    }

    private void consumePromoTokens(User owner, Item item, PromoClaim selectedPromoClaim, int promoToUse) {
        if (selectedPromoClaim == null) {
            throw new IllegalStateException("No promo code was selected for this listing.");
        }

        PromoClaim claim = promoClaimRepository.findById(selectedPromoClaim.getId())
                .orElseThrow(() -> new IllegalStateException("Selected promo code could not be found."));
        int usable = Math.min(claim.getRemainingTokens(), promoToUse);
        if (usable < promoToUse) {
            throw new IllegalStateException("Selected promo code does not have enough remaining token credit.");
        }

        claim.setRemainingTokens(claim.getRemainingTokens() - usable);
        if (claim.getRemainingTokens() == 0) {
            claim.setStatus(PromoClaimStatus.USED);
        }
        promoClaimRepository.save(claim);
        promoUsageRepository.save(PromoUsage.builder()
                .promoClaim(claim)
                .item(item)
                .tokensUsed(usable)
                .build());

        tokenTransactionRepository.save(TokenTransaction.builder()
                .user(owner)
                .tokensChanged(-promoToUse)
                .reason("PROMO_APPLIED_TO_LISTING")
                .build());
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
}
