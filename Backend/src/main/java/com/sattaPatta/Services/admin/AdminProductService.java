package com.sattaPatta.Services.admin;

import com.sattaPatta.DTO.Admin.AdminCreateProductRequest;
import com.sattaPatta.Enums.ItemCategory;
import com.sattaPatta.DTO.Admin.AdminProductResponse;
import com.sattaPatta.Enums.ItemGender;
import com.sattaPatta.Enums.ItemStatus;
import com.sattaPatta.Enums.ItemType;
import com.sattaPatta.Enums.ProductAction;
import com.sattaPatta.Enums.Role;
import com.sattaPatta.Models.Item;
import com.sattaPatta.Models.ItemVerification;
import com.sattaPatta.Models.Recycling;
import com.sattaPatta.Models.User;
import com.sattaPatta.Repositories.ItemRepository;
import com.sattaPatta.Repositories.ItemVerificationRepository;
import com.sattaPatta.Repositories.RecyclingRepository;
import com.sattaPatta.Repositories.UserRepository;
import com.sattaPatta.Services.ImageStorageService;
import com.sattaPatta.Services.ListingChargeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AdminProductService {

    private final ItemRepository itemRepository;
    private final ItemVerificationRepository itemVerificationRepository;
    private final RecyclingRepository recyclingRepository;
    private final UserRepository userRepository;
    private final ListingChargeService listingChargeService;
    private final ImageStorageService imageStorageService;
    private final AdminActionMailService adminActionMailService;

    @Transactional(readOnly = true)
    public List<AdminProductResponse> listProducts() {
        return itemRepository.listAdminProductsNative().stream()
                .map(this::withResolvedImages)
                .toList();
    }

    @Transactional
    public AdminProductResponse createProduct(AdminCreateProductRequest request) {
        User owner = resolveOwner(request.getSellerPhone());
        if (ItemType.SELL.equals(request.getListingType()) && request.getPrice() == null) {
            throw new IllegalArgumentException("Price is required for sell listings");
        }

        int normalizedPrice = ItemType.DONATE.equals(request.getListingType()) || ItemType.RECYCLE.equals(request.getListingType())
                ? 0
                : request.getPrice();

        Item item = Item.builder()
                .user(owner)
                .title(request.getName())
                .category(request.getCategory())
                .customCategory(resolveCustomCategory(request.getCategory(), request.getCustomCategory()))
                .gender(request.getGender() != null ? request.getGender() : ItemGender.UNISEX)
                .description(request.getDescription())
                .price(normalizedPrice)
                .itemAge(request.getItemAge())
                .itemType(request.getListingType())
                .isStore(ItemType.SELL.equals(request.getListingType()))
                .status(ItemStatus.PENDING_VERIFICATION)
                .isDeleted(false)
                .build();

        Item saved = itemRepository.save(item);
        return toResponse(saved);
    }

    @Transactional
    public AdminProductResponse handleAction(Long id, ProductAction action, String notes) {
        Item item = itemRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        User admin = resolveCurrentUser();
        if (admin.getRole() != Role.ADMIN && admin.getRole() != Role.SUPER_ADMIN) {
            throw new IllegalStateException("Only administrators can moderate listings");
        }

        ItemStatus currentStatus = item.getStatus() != null ? item.getStatus() : ItemStatus.PENDING_VERIFICATION;
        validateModerationAction(currentStatus, action);

        switch (action) {
            case APPROVE -> {
                listingChargeService.applyApprovalCharge(item);
                item.setStatus(ItemStatus.VERIFIED);
                syncRecyclingRecordIfNeeded(item);
            }
            case REJECT -> item.setStatus(ItemStatus.REMOVED);
            default -> throw new IllegalArgumentException("Unsupported action");
        }
        item.setIsDeleted(false);

        Item updated = itemRepository.save(item);
        ItemVerification verification = itemVerificationRepository.findByItemId(updated.getId())
                .orElseGet(() -> ItemVerification.builder().item(updated).build());
        verification.setItem(updated);
        verification.setAdmin(admin);
        verification.setApproved(ProductAction.APPROVE.equals(action));
        verification.setRemarks(resolveVerificationNotes(action, notes));
        verification = itemVerificationRepository.save(verification);
        adminActionMailService.notifyProductModeration(updated, action, verification.getRemarks());

        return toResponse(updated, verification);
    }

    private AdminProductResponse toResponse(Item item) {
        return toResponse(item, null);
    }

    private AdminProductResponse toResponse(Item item, ItemVerification verification) {
        return AdminProductResponse.builder()
                .id(item.getId())
                .title(item.getTitle())
                .category(item.getCategoryDisplay())
                .gender(item.getGender() != null ? item.getGender().name() : null)
                .primaryImage(imageStorageService.resolveProductImageUrl(item.getPrimaryImage(), null))
                .secondaryImage(imageStorageService.resolveProductImageUrl(item.getSecondaryImage(), null))
                .seller(item.getUser() != null ? item.getUser().getUsername() : "Unknown")
                .listingType(resolveListingType(item))
                .price(item.getPrice())
                .status(item.getStatus() != null ? item.getStatus().name() : ItemStatus.PENDING_VERIFICATION.name())
                .createdAt(item.getCreatedAt())
                .verificationNotes(verification != null ? verification.getRemarks() : null)
                .reviewedBy(verification != null && verification.getAdmin() != null ? verification.getAdmin().getUsername() : null)
                .reviewedAt(verification != null ? verification.getCreatedAt() : null)
                .listingTokenCost(item.getListingTokenCost())
                .promoTokensUsed(item.getPromoTokensUsed())
                .walletTokensUsed(item.getWalletTokensUsed())
                .listingChargeAppliedAt(item.getListingChargeAppliedAt())
                .build();
    }

    private AdminProductResponse withResolvedImages(AdminProductResponse response) {
        response.setPrimaryImage(imageStorageService.resolveProductImageUrl(response.getPrimaryImage(), null));
        response.setSecondaryImage(imageStorageService.resolveProductImageUrl(response.getSecondaryImage(), null));
        return response;
    }

    private void validateModerationAction(ItemStatus currentStatus, ProductAction action) {
        if (!ItemStatus.PENDING_VERIFICATION.equals(currentStatus)) {
            throw new IllegalStateException("Only pending listings can be moderated");
        }
    }

    private String resolveVerificationNotes(ProductAction action, String notes) {
        String normalizedNotes = notes == null ? null : notes.trim();
        if (ProductAction.REJECT.equals(action)) {
            if (normalizedNotes == null || normalizedNotes.isBlank()) {
                throw new IllegalArgumentException("Rejection notes are required");
            }
            return normalizedNotes;
        }
        if (normalizedNotes == null || normalizedNotes.isBlank()) {
            return "Approved for storefront";
        }
        return normalizedNotes;
    }

    private String resolveListingType(Item item) {
        if (item.getItemType() != null) {
            return item.getItemType().name();
        }
        return Boolean.TRUE.equals(item.getIsStore()) ? ItemType.SELL.name() : ItemType.DONATE.name();
    }

    private void syncRecyclingRecordIfNeeded(Item item) {
        if (!ItemType.RECYCLE.equals(item.getItemType())) {
            return;
        }
        Recycling recycling = recyclingRepository.findByItem(item)
                .orElseGet(() -> Recycling.builder()
                        .item(item)
                        .user(item.getUser())
                        .creditsAwarded(0)
                        .build());
        recycling.setItem(item);
        recycling.setUser(item.getUser());
        if (recycling.getItemCondition() == null || recycling.getItemCondition().isBlank()) {
            recycling.setItemCondition("Ready for recycling");
        }
        recycling.setCreditsAwarded(Math.max(recycling.getCreditsAwarded(), 0));
        if (recycling.getStatus() == null
                || recycling.getStatus().isBlank()
                || "PENDING".equalsIgnoreCase(recycling.getStatus())
                || "REQUESTED".equalsIgnoreCase(recycling.getStatus())) {
            recycling.setStatus("PICKUP_PENDING");
        }
        recyclingRepository.save(recycling);
    }

    private String resolveCustomCategory(ItemCategory category, String customCategory) {
        if (!ItemCategory.OTHER.equals(category) || customCategory == null) {
            return null;
        }
        String normalized = customCategory.trim();
        return normalized.isEmpty() ? null : normalized;
    }

    private User resolveOwner(String sellerPhone) {
        if (sellerPhone != null && !sellerPhone.isBlank()) {
            Optional<User> explicitSeller = userRepository.findByPhone(sellerPhone);
            if (explicitSeller.isPresent()) {
                return explicitSeller.get();
            }
            throw new IllegalArgumentException("Seller with phone " + sellerPhone + " not found");
        }

        User current = resolveCurrentUser();
        if (current.getRole() != Role.ADMIN && current.getRole() != Role.SUPER_ADMIN) {
            throw new IllegalStateException("Only administrators can create catalog entries");
        }
        return current;
    }

    private User resolveCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalStateException("Not authenticated");
        }

        return userRepository.findByPhone(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("User not found"));
    }
}

