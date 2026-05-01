package com.sattaPatta.Services;

import com.sattaPatta.DTO.Customer.PromoClaimViewDto;
import com.sattaPatta.DTO.Customer.PromoCollectionSummaryDto;
import com.sattaPatta.DTO.Customer.PromoDetailDto;
import com.sattaPatta.DTO.Customer.PromoPublicCardDto;
import com.sattaPatta.Enums.PromoClaimStatus;
import com.sattaPatta.Enums.PromoCodeType;
import com.sattaPatta.Models.PlatformSettings;
import com.sattaPatta.Models.PromoClaim;
import com.sattaPatta.Models.PromoCode;
import com.sattaPatta.Models.TokenTransaction;
import com.sattaPatta.Models.TokenWallet;
import com.sattaPatta.Models.User;
import com.sattaPatta.Repositories.PlatformSettingsRepository;
import com.sattaPatta.Repositories.PromoClaimRepository;
import com.sattaPatta.Repositories.PromoCodeRepository;
import com.sattaPatta.Repositories.TokenTransactionRepository;
import com.sattaPatta.Repositories.TokenWalletRepository;
import com.sattaPatta.Repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CustomerPromoCodeService {

    private final PromoCodeRepository promoCodeRepository;
    private final PromoClaimRepository promoClaimRepository;
    private final TokenWalletRepository tokenWalletRepository;
    private final TokenTransactionRepository tokenTransactionRepository;
    private final UserRepository userRepository;
    private final PlatformSettingsRepository platformSettingsRepository;

    @Transactional
    public void collectPromoCode(String rawCode) {
        User user = resolveCurrentUser();
        expireClaimsIfNeeded();

        String normalizedCode = normalizeCode(rawCode);
        PromoCode promoCode = promoCodeRepository.findByCodeIgnoreCase(normalizedCode)
                .orElseThrow(() -> new IllegalArgumentException("Promo code not found."));

        LocalDateTime now = LocalDateTime.now();
        if (!promoCode.isActive()) {
            throw new IllegalStateException("This promo code is not active.");
        }
        if (promoCode.getValidFrom() != null && now.isBefore(promoCode.getValidFrom())) {
            throw new IllegalStateException("This promo code is not available yet.");
        }
        if (promoCode.getValidUntil() != null && now.isAfter(promoCode.getValidUntil())) {
            throw new IllegalStateException("This promo code has expired.");
        }
        if (promoCode.getTotalQuantity() != null && promoCode.getCollectedCount() >= promoCode.getTotalQuantity()) {
            throw new IllegalStateException("This promo code has reached its collection limit.");
        }

        long claimCount = promoClaimRepository.countByUserAndPromoCode(user, promoCode);
        int perUserLimit = Math.max(promoCode.getPerUserLimit(), 1);
        if (claimCount >= perUserLimit) {
            throw new IllegalStateException("You have reached the collection limit for this promo code.");
        }

        if (resolvePromoType(promoCode) == PromoCodeType.TOKEN_CREDIT) {
            int creditedTokens = resolveClaimedTokens(promoCode);
            TokenWallet wallet = tokenWalletRepository.findByUser(user)
                    .orElseGet(() -> tokenWalletRepository.save(TokenWallet.builder()
                            .user(user)
                            .balance(0)
                            .build()));
            wallet.setBalance(Math.max(wallet.getBalance(), 0) + creditedTokens);
            tokenWalletRepository.save(wallet);
            tokenTransactionRepository.save(TokenTransaction.builder()
                    .user(user)
                    .tokensChanged(creditedTokens)
                    .reason("PROMO_TOKEN_CREDIT_COLLECTED")
                    .build());
            promoClaimRepository.save(PromoClaim.builder()
                    .promoCode(promoCode)
                    .user(user)
                    .claimedTokens(creditedTokens)
                    .remainingTokens(0)
                    .claimedFreeListings(0)
                    .remainingFreeListings(0)
                    .expiresAt(promoCode.getValidUntil())
                    .status(PromoClaimStatus.USED)
                    .build());
        } else {
            promoClaimRepository.save(PromoClaim.builder()
                    .promoCode(promoCode)
                    .user(user)
                    .claimedTokens(0)
                    .remainingTokens(0)
                    .claimedFreeListings(resolveClaimedFreeListings(promoCode))
                    .remainingFreeListings(resolveClaimedFreeListings(promoCode))
                    .expiresAt(promoCode.getValidUntil())
                    .status(PromoClaimStatus.ACTIVE)
                    .build());
        }

        promoCode.setCollectedCount(promoCode.getCollectedCount() + 1);
        promoCodeRepository.save(promoCode);
    }

    @Transactional
    public void collectPromoCode(Long promoCodeId) {
        PromoCode promoCode = promoCodeRepository.findById(promoCodeId)
                .orElseThrow(() -> new IllegalArgumentException("Promo code not found."));
        collectPromoCode(promoCode.getCode());
    }

    @Transactional
    public PromoCollectionSummaryDto getMyPromoSummary() {
        User user = resolveCurrentUser();
        expireClaimsIfNeeded();

        int walletTokens = tokenWalletRepository.findByUser(user)
                .map(TokenWallet::getBalance)
                .orElse(0);
        int promoTokens = 0;
        int freeListingCredits = promoClaimRepository.sumAvailableFreeListings(user, PromoClaimStatus.ACTIVE, LocalDateTime.now());
        int tokensPerListing = Math.max(loadSettings().getTokensPerListing(), 0);
        int expectedPromoApplied = 0;
        int expectedWalletApplied = freeListingCredits > 0 ? 0 : tokensPerListing;

        List<PromoClaimViewDto> claims = promoClaimRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .map(this::toClaimView)
                .toList();

        return PromoCollectionSummaryDto.builder()
                .walletTokens(walletTokens)
                .promoTokens(promoTokens)
                .freeListingCredits(freeListingCredits)
                .usableTokens(walletTokens)
                .tokensPerListing(tokensPerListing)
                .expectedPromoApplied(expectedPromoApplied)
                .expectedWalletApplied(expectedWalletApplied)
                .expectedFreeListingApplied(false)
                .claims(claims)
                .build();
    }

    @Transactional
    public List<PromoPublicCardDto> getFeaturedPromoCodes() {
        expireClaimsIfNeeded();
        LocalDateTime now = LocalDateTime.now();
        return promoCodeRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(code -> code.isActive())
                .filter(code -> code.getValidFrom() == null || !now.isBefore(code.getValidFrom()))
                .filter(code -> code.getValidUntil() == null || !now.isAfter(code.getValidUntil()))
                .filter(code -> code.getTotalQuantity() == null || code.getCollectedCount() < code.getTotalQuantity())
                .limit(3)
                .map(this::toPublicCard)
                .toList();
    }

    @Transactional
    public PromoDetailDto getPromoDetail(Long promoCodeId) {
        expireClaimsIfNeeded();
        PromoCode promoCode = promoCodeRepository.findById(promoCodeId)
                .orElseThrow(() -> new IllegalArgumentException("Promo code not found."));

        User currentUser = resolveCurrentUserOrNull();
        boolean alreadyCollected = currentUser != null && promoClaimRepository.countByUserAndPromoCode(currentUser, promoCode) > 0;
        Integer remainingQuantity = promoCode.getTotalQuantity() == null
                ? null
                : Math.max(promoCode.getTotalQuantity() - promoCode.getCollectedCount(), 0);
        boolean collectible = promoCode.isActive()
                && (remainingQuantity == null || remainingQuantity > 0);

        if (promoCode.getValidFrom() != null && LocalDateTime.now().isBefore(promoCode.getValidFrom())) {
            collectible = false;
        }
        if (promoCode.getValidUntil() != null && LocalDateTime.now().isAfter(promoCode.getValidUntil())) {
            collectible = false;
        }
        if (alreadyCollected && promoClaimRepository.countByUserAndPromoCode(currentUser, promoCode) >= promoCode.getPerUserLimit()) {
            collectible = false;
        }

        return PromoDetailDto.builder()
                .id(promoCode.getId())
                .code(promoCode.getCode())
                .title(promoCode.getTitle())
                .description(promoCode.getDescription())
                .image(resolvePublicImage(promoCode.getImage()))
                .promoType(resolvePromoType(promoCode))
                .tokenValue(promoCode.getTokenValue())
                .freeListingCount(promoCode.getFreeListingCount())
                .totalQuantity(promoCode.getTotalQuantity())
                .collectedCount(promoCode.getCollectedCount())
                .remainingQuantity(remainingQuantity)
                .perUserLimit(promoCode.getPerUserLimit())
                .active(promoCode.isActive())
                .validFrom(promoCode.getValidFrom())
                .validUntil(promoCode.getValidUntil())
                .alreadyCollected(alreadyCollected)
                .collectible(collectible)
                .build();
    }

    @Transactional
    public void expireClaimsIfNeeded() {
        LocalDateTime now = LocalDateTime.now();
        List<PromoClaim> expiredClaims = promoClaimRepository.findExpiredActiveClaims(PromoClaimStatus.ACTIVE, now);
        for (PromoClaim claim : expiredClaims) {
            claim.setStatus(PromoClaimStatus.EXPIRED);
            promoClaimRepository.save(claim);
        }
    }

    private PromoClaimViewDto toClaimView(PromoClaim claim) {
        return PromoClaimViewDto.builder()
                .claimId(claim.getId())
                .code(claim.getPromoCode().getCode())
                .title(claim.getPromoCode().getTitle())
                .promoType(resolvePromoType(claim.getPromoCode()))
                .claimedTokens(claim.getClaimedTokens())
                .remainingTokens(claim.getRemainingTokens())
                .claimedFreeListings(claim.getClaimedFreeListings())
                .remainingFreeListings(claim.getRemainingFreeListings())
                .status(claim.getStatus().name())
                .expiresAt(claim.getExpiresAt())
                .claimedAt(claim.getCreatedAt())
                .build();
    }

    private PromoPublicCardDto toPublicCard(PromoCode promoCode) {
        return PromoPublicCardDto.builder()
                .id(promoCode.getId())
                .code(promoCode.getCode())
                .title(promoCode.getTitle())
                .description(promoCode.getDescription())
                .image(resolvePublicImage(promoCode.getImage()))
                .promoType(resolvePromoType(promoCode))
                .tokenValue(promoCode.getTokenValue())
                .freeListingCount(promoCode.getFreeListingCount())
                .remainingQuantity(promoCode.getTotalQuantity() == null ? null : Math.max(promoCode.getTotalQuantity() - promoCode.getCollectedCount(), 0))
                .validUntil(promoCode.getValidUntil())
                .build();
    }

    private PlatformSettings loadSettings() {
        return platformSettingsRepository.findTopByOrderByIdAsc()
                .orElseGet(() -> PlatformSettings.builder()
                        .tokenPrice(100)
                        .tokensPerListing(1)
                        .boostCost(2)
                        .build());
    }

    private String normalizeCode(String rawCode) {
        if (rawCode == null || rawCode.isBlank()) {
            throw new IllegalArgumentException("Promo code is required.");
        }
        return rawCode.trim().toUpperCase(Locale.ROOT);
    }

    private int resolveClaimedTokens(PromoCode promoCode) {
        return resolvePromoType(promoCode) == PromoCodeType.TOKEN_CREDIT
                ? Math.max(promoCode.getTokenValue() == null ? 0 : promoCode.getTokenValue(), 0)
                : 0;
    }

    private int resolveClaimedFreeListings(PromoCode promoCode) {
        return resolvePromoType(promoCode) == PromoCodeType.FREE_LISTING
                ? Math.max(promoCode.getFreeListingCount() == null ? 0 : promoCode.getFreeListingCount(), 0)
                : 0;
    }

    private PromoCodeType resolvePromoType(PromoCode promoCode) {
        return promoCode.getPromoType() == null ? PromoCodeType.TOKEN_CREDIT : promoCode.getPromoType();
    }

    private User resolveCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalStateException("You need to be logged in to collect promo codes.");
        }

        return userRepository.findByPhone(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Your account could not be found."));
    }

    private User resolveCurrentUserOrNull() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            return null;
        }

        return userRepository.findByPhone(authentication.getName()).orElse(null);
    }

    private String resolvePublicImage(String image) {
        if (image == null || image.isBlank()) {
            return null;
        }
        if (image.startsWith("/images/") || image.startsWith("http://") || image.startsWith("https://")) {
            return image;
        }
        return "/images/uploads/" + image;
    }
}
