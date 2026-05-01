package com.sattaPatta.Services.admin;

import com.sattaPatta.DTO.Admin.AdminCreatePromoCodeRequest;
import com.sattaPatta.DTO.Admin.AdminPromoCodeResponse;
import com.sattaPatta.DTO.Admin.AdminPromoReportClaimRow;
import com.sattaPatta.DTO.Admin.AdminPromoReportResponse;
import com.sattaPatta.Enums.PromoCodeType;
import com.sattaPatta.Models.PromoClaim;
import com.sattaPatta.Models.PromoCode;
import com.sattaPatta.Models.User;
import com.sattaPatta.Repositories.PromoClaimRepository;
import com.sattaPatta.Repositories.PromoCodeRepository;
import com.sattaPatta.Repositories.PromoUsageRepository;
import com.sattaPatta.Repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AdminPromoCodeService {
    private static final String UPLOAD_DIR = "src/main/resources/static/images/uploads";

    private final PromoCodeRepository promoCodeRepository;
    private final PromoClaimRepository promoClaimRepository;
    private final PromoUsageRepository promoUsageRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<AdminPromoCodeResponse> listPromoCodes() {
        return promoCodeRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AdminPromoReportResponse getReport() {
        List<PromoCode> promoCodes = promoCodeRepository.findAllByOrderByCreatedAtDesc();
        List<PromoClaim> recentClaims = promoClaimRepository.findTop20ByOrderByCreatedAtDesc();

        int activeCodes = (int) promoCodes.stream().filter(PromoCode::isActive).count();
        int totalClaims = (int) promoClaimRepository.count();
        int totalIssuedTokens = promoCodes.stream()
                .map(this::toResponse)
                .mapToInt(response -> response.getTotalIssuedTokens() == null ? 0 : response.getTotalIssuedTokens())
                .sum();
        int totalRemainingTokens = promoCodes.stream()
                .map(this::toResponse)
                .mapToInt(response -> response.getTotalRemainingTokens() == null ? 0 : response.getTotalRemainingTokens())
                .sum();
        int totalUsedTokens = promoCodes.stream()
                .map(this::toResponse)
                .mapToInt(response -> response.getTotalUsedTokens() == null ? 0 : response.getTotalUsedTokens())
                .sum();
        int totalIssuedFreeListings = promoCodes.stream()
                .map(this::toResponse)
                .mapToInt(response -> response.getTotalIssuedFreeListings() == null ? 0 : response.getTotalIssuedFreeListings())
                .sum();
        int totalRemainingFreeListings = promoCodes.stream()
                .map(this::toResponse)
                .mapToInt(response -> response.getTotalRemainingFreeListings() == null ? 0 : response.getTotalRemainingFreeListings())
                .sum();
        int totalUsedFreeListings = promoCodes.stream()
                .map(this::toResponse)
                .mapToInt(response -> response.getTotalUsedFreeListings() == null ? 0 : response.getTotalUsedFreeListings())
                .sum();

        return AdminPromoReportResponse.builder()
                .totalCodes(promoCodes.size())
                .activeCodes(activeCodes)
                .totalClaims(totalClaims)
                .totalIssuedTokens(totalIssuedTokens)
                .totalRemainingTokens(totalRemainingTokens)
                .totalUsedTokens(totalUsedTokens)
                .totalIssuedFreeListings(totalIssuedFreeListings)
                .totalRemainingFreeListings(totalRemainingFreeListings)
                .totalUsedFreeListings(totalUsedFreeListings)
                .recentClaims(recentClaims.stream().map(this::toClaimRow).toList())
                .build();
    }

    @Transactional
    public AdminPromoCodeResponse createPromoCode(AdminCreatePromoCodeRequest request) {
        validateRequest(request);
        String normalizedCode = request.getCode().trim().toUpperCase(Locale.ROOT);
        if (promoCodeRepository.findByCodeIgnoreCase(normalizedCode).isPresent()) {
            throw new IllegalArgumentException("Promo code already exists.");
        }

        PromoCode saved = promoCodeRepository.save(PromoCode.builder()
                .code(normalizedCode)
                .title(request.getTitle().trim())
                .description(normalizeNullable(request.getDescription()))
                .image(storeImage(request.getImageFile(), normalizedCode))
                .promoType(request.getPromoType())
                .tokenValue(request.getTokenValue())
                .freeListingCount(request.getFreeListingCount())
                .totalQuantity(request.getTotalQuantity())
                .collectedCount(0)
                .perUserLimit(Math.max(request.getPerUserLimit(), 1))
                .active(request.isActive())
                .validFrom(request.getValidFrom())
                .validUntil(request.getValidUntil())
                .createdBy(resolveCurrentUser())
                .build());

        return toResponse(saved);
    }

    @Transactional
    public AdminPromoCodeResponse updatePromoCode(Long id, AdminCreatePromoCodeRequest request) {
        validateRequest(request);
        PromoCode promoCode = promoCodeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Promo code not found."));

        String normalizedCode = request.getCode().trim().toUpperCase(Locale.ROOT);
        promoCodeRepository.findByCodeIgnoreCase(normalizedCode)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("Promo code already exists.");
                });

        promoCode.setCode(normalizedCode);
        promoCode.setTitle(request.getTitle().trim());
        promoCode.setDescription(normalizeNullable(request.getDescription()));
        String newImage = storeImage(request.getImageFile(), normalizedCode);
        if (newImage != null) {
            deleteImageIfPresent(promoCode.getImage());
            promoCode.setImage(newImage);
        }
        promoCode.setPromoType(request.getPromoType());
        promoCode.setTokenValue(request.getTokenValue());
        promoCode.setFreeListingCount(request.getFreeListingCount());
        promoCode.setTotalQuantity(request.getTotalQuantity());
        promoCode.setPerUserLimit(Math.max(request.getPerUserLimit(), 1));
        promoCode.setActive(request.isActive());
        promoCode.setValidFrom(request.getValidFrom());
        promoCode.setValidUntil(request.getValidUntil());

        return toResponse(promoCodeRepository.save(promoCode));
    }

    @Transactional
    public AdminPromoCodeResponse updateStatus(Long id, boolean active) {
        PromoCode promoCode = promoCodeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Promo code not found."));
        promoCode.setActive(active);
        return toResponse(promoCodeRepository.save(promoCode));
    }

    private void validateRequest(AdminCreatePromoCodeRequest request) {
        PromoCodeType promoType = request.getPromoType() == null ? PromoCodeType.TOKEN_CREDIT : request.getPromoType();
        request.setPromoType(promoType);
        if (promoType == PromoCodeType.TOKEN_CREDIT) {
            if (request.getTokenValue() == null || request.getTokenValue() < 1) {
                throw new IllegalArgumentException("Token value is required for token credit promo codes.");
            }
            request.setFreeListingCount(null);
        } else if (promoType == PromoCodeType.FREE_LISTING) {
            if (request.getFreeListingCount() == null || request.getFreeListingCount() < 1) {
                throw new IllegalArgumentException("Free listing count is required for free listing promo codes.");
            }
            request.setTokenValue(null);
        }
        if (request.getValidFrom() != null && request.getValidUntil() != null
                && request.getValidUntil().isBefore(request.getValidFrom())) {
            throw new IllegalArgumentException("Promo validity window is invalid.");
        }
    }

    private AdminPromoCodeResponse toResponse(PromoCode promoCode) {
        List<PromoClaim> claims = promoClaimRepository.findByPromoCode(promoCode);
        int totalIssuedTokens = claims.stream().mapToInt(PromoClaim::getClaimedTokens).sum();
        int totalRemainingTokens = claims.stream().mapToInt(PromoClaim::getRemainingTokens).sum();
        int totalIssuedFreeListings = claims.stream().mapToInt(PromoClaim::getClaimedFreeListings).sum();
        int totalRemainingFreeListings = claims.stream().mapToInt(PromoClaim::getRemainingFreeListings).sum();
        int totalUsedTokens = promoUsageRepository.sumTokensUsedByPromoCode(promoCode.getId());
        int totalUsedFreeListings = promoUsageRepository.sumFreeListingsUsedByPromoCode(promoCode.getId());
        Integer remainingQuantity = promoCode.getTotalQuantity() == null
                ? null
                : Math.max(promoCode.getTotalQuantity() - promoCode.getCollectedCount(), 0);

        return AdminPromoCodeResponse.builder()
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
                .totalIssuedTokens(totalIssuedTokens)
                .totalRemainingTokens(totalRemainingTokens)
                .totalUsedTokens(totalUsedTokens)
                .totalIssuedFreeListings(totalIssuedFreeListings)
                .totalRemainingFreeListings(totalRemainingFreeListings)
                .totalUsedFreeListings(totalUsedFreeListings)
                .createdBy(promoCode.getCreatedBy() != null ? promoCode.getCreatedBy().getUsername() : null)
                .createdAt(promoCode.getCreatedAt())
                .build();
    }

    private PromoCodeType resolvePromoType(PromoCode promoCode) {
        return promoCode.getPromoType() == null ? PromoCodeType.TOKEN_CREDIT : promoCode.getPromoType();
    }

    private String normalizeNullable(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return normalized.isEmpty() ? null : normalized;
    }

    private String storeImage(MultipartFile file, String preferredBaseName) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.toLowerCase(Locale.ENGLISH).startsWith("image/")) {
            throw new IllegalArgumentException("Only image uploads are allowed");
        }

        String extension = "";
        String originalName = file.getOriginalFilename();
        if (originalName != null && originalName.contains(".")) {
            extension = originalName.substring(originalName.lastIndexOf(".")).toLowerCase(Locale.ENGLISH);
        }

        String safeBaseName = preferredBaseName.replaceAll("[^A-Za-z0-9_-]", "");
        String filename = "Promo_" + safeBaseName + "_" + System.currentTimeMillis() + extension;
        try {
            Path uploadPath = Paths.get(System.getProperty("user.dir"), UPLOAD_DIR);
            Files.createDirectories(uploadPath);
            Path target = uploadPath.resolve(filename);
            file.transferTo(target.toFile());
            return filename;
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to store image. Please try again.");
        }
    }

    private void deleteImageIfPresent(String image) {
        if (image == null || image.isBlank() || image.startsWith("/images/") || image.startsWith("http://") || image.startsWith("https://")) {
            return;
        }
        try {
            Path uploadPath = Paths.get(System.getProperty("user.dir"), UPLOAD_DIR);
            Files.deleteIfExists(uploadPath.resolve(image));
        } catch (IOException ignored) {
        }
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

    private User resolveCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalStateException("Not authenticated");
        }

        return userRepository.findByPhone(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("User not found"));
    }

    private AdminPromoReportClaimRow toClaimRow(PromoClaim claim) {
        return AdminPromoReportClaimRow.builder()
                .claimId(claim.getId())
                .code(claim.getPromoCode().getCode())
                .title(claim.getPromoCode().getTitle())
                .promoType(resolvePromoType(claim.getPromoCode()))
                .userName(claim.getUser() != null ? claim.getUser().getUsername() : "Unknown")
                .claimedTokens(claim.getClaimedTokens())
                .remainingTokens(claim.getRemainingTokens())
                .claimedFreeListings(claim.getClaimedFreeListings())
                .remainingFreeListings(claim.getRemainingFreeListings())
                .status(claim.getStatus().name())
                .expiresAt(claim.getExpiresAt())
                .claimedAt(claim.getCreatedAt())
                .build();
    }
}
