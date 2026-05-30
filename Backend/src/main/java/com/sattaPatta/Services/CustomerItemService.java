package com.sattaPatta.Services;

import com.sattaPatta.DTO.Item.AddItemRequest;
import com.sattaPatta.Enums.ItemCategory;
import com.sattaPatta.Enums.ItemStatus;
import com.sattaPatta.Enums.ItemType;
import com.sattaPatta.Enums.PromoCodeType;
import com.sattaPatta.Models.Item;
import com.sattaPatta.Models.PromoClaim;
import com.sattaPatta.Models.Recycling;
import com.sattaPatta.Models.User;
import com.sattaPatta.Repositories.ItemRepository;
import com.sattaPatta.Repositories.PromoClaimRepository;
import com.sattaPatta.Repositories.RecyclingRepository;
import com.sattaPatta.Repositories.TokenWalletRepository;
import com.sattaPatta.Repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CustomerItemService {

    private final ItemRepository itemRepository;
    private final TokenWalletRepository tokenWalletRepository;
    private final UserRepository userRepository;
    private final PromoClaimRepository promoClaimRepository;
    private final RecyclingRepository recyclingRepository;
    private final ImageStorageService imageStorageService;

    @Transactional
    public Item createItem(AddItemRequest request) {
        User user = resolveCurrentUser();

        String primaryImage = storeImage(request.getPrimaryImageFile(), user, true);
        String secondaryImage = storeImage(request.getSecondaryImageFile(), user, false);

        Integer normalizedPrice = normalizedPrice(request);
        PromoClaim selectedPromoClaim = allowsListingPromo(request.getItemType())
                ? resolveSelectedPromoClaim(user, request.getSelectedPromoClaimId())
                : null;

        Item item = Item.builder()
                .user(user)
                .title(request.getTitle())
                .description(request.getDescription())
                .price(normalizedPrice)
                .category(isRecycle(request) ? null : request.getCategory())
                .customCategory(isRecycle(request) ? null : resolveCustomCategory(request.getCategory(), request.getCustomCategory()))
                .gender(isRecycle(request) ? null : request.getGender())
                .itemAge(isRecycle(request) ? null : request.getItemAge())
                .itemType(request.getItemType())
                .status(ItemStatus.PENDING_VERIFICATION)
                .isStore(ItemType.SELL.equals(request.getItemType()))
                .isDeleted(false)
                .selectedPromoClaim(selectedPromoClaim)
                .primaryImage(primaryImage)
                .secondaryImage(secondaryImage)
                .build();

        Item saved = itemRepository.save(item);
        syncRecyclingRequest(saved, request, "REQUESTED");
        return saved;
    }

    @Transactional
    public Item updateItem(Long itemId, AddItemRequest request) {
        User user = resolveCurrentUser();
        Item item = itemRepository.findByIdAndUser(itemId, user)
                .orElseThrow(() -> new IllegalStateException("The requested item could not be found."));

        if (ItemStatus.SOLD.equals(item.getStatus())) {
            throw new IllegalStateException("Sold items cannot be edited.");
        }

        String primaryImage = storeImage(request.getPrimaryImageFile(), user, false);
        String secondaryImage = storeImage(request.getSecondaryImageFile(), user, false);
        Integer normalizedPrice = normalizedPrice(request);
        PromoClaim selectedPromoClaim = allowsListingPromo(request.getItemType())
                ? resolveSelectedPromoClaim(user, request.getSelectedPromoClaimId())
                : null;

        item.setTitle(request.getTitle());
        item.setDescription(request.getDescription());
        item.setPrice(normalizedPrice);
        item.setCategory(isRecycle(request) ? null : request.getCategory());
        item.setCustomCategory(isRecycle(request) ? null : resolveCustomCategory(request.getCategory(), request.getCustomCategory()));
        item.setGender(isRecycle(request) ? null : request.getGender());
        item.setItemAge(isRecycle(request) ? null : request.getItemAge());
        item.setItemType(request.getItemType());
        item.setIsStore(ItemType.SELL.equals(request.getItemType()));
        item.setStatus(ItemStatus.PENDING_VERIFICATION);
        item.setIsDeleted(false);
        item.setSelectedPromoClaim(selectedPromoClaim);

        if (primaryImage != null) {
            imageStorageService.deleteObjectIfManaged(item.getPrimaryImage());
            item.setPrimaryImage(primaryImage);
        }
        if (secondaryImage != null) {
            imageStorageService.deleteObjectIfManaged(item.getSecondaryImage());
            item.setSecondaryImage(secondaryImage);
        }

        Item saved = itemRepository.save(item);
        if (isRecycle(request)) {
            syncRecyclingRequest(saved, request, "REQUESTED");
        } else {
            cancelRecyclingRequestIfPresent(saved);
        }
        return saved;
    }

    public List<Item> getMyItems() {
        User user = resolveCurrentUser();
        return itemRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .map(this::withResolvedImages)
                .toList();
    }

    public int getMyTokenBalance() {
        User user = resolveCurrentUser();
        return tokenWalletRepository.findByUser(user)
                .map(wallet -> wallet.getBalance())
                .orElse(0);
    }

    private User resolveCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalStateException("You need to be logged in to add an item");
        }

        return userRepository.findByPhone(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Your account could not be found"));
    }

    private String storeImage(MultipartFile file, User user, boolean required) {
        if (file == null || file.isEmpty()) {
            if (required) {
                throw new IllegalStateException("Primary image is required");
            }
            return null;
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.toLowerCase(Locale.ENGLISH).startsWith("image/")) {
            throw new IllegalArgumentException("Only image uploads are allowed");
        }

        return imageStorageService.storeImage(file, "product-items/users/" + user.getId());
    }

    private Item withResolvedImages(Item item) {
        item.setPrimaryImage(imageStorageService.resolveProductImageUrl(item.getPrimaryImage(), null));
        item.setSecondaryImage(imageStorageService.resolveProductImageUrl(item.getSecondaryImage(), null));
        if (ItemType.RECYCLE.equals(item.getItemType())) {
            recyclingRepository.findByItem(item).ifPresent(recycling -> {
                item.setRecycleItemCount(recycling.getItemCount());
                item.setRecycleApproxWeightKg(recycling.getApproximateWeightKg());
                item.setRecycleCondition(recycling.getItemCondition());
                item.setRecycleNotes(recycling.getNotes());
            });
        }
        return item;
    }

    private String resolveCustomCategory(ItemCategory category, String customCategory) {
        if (!ItemCategory.OTHER.equals(category) || customCategory == null) {
            return null;
        }
        String normalized = customCategory.trim();
        return normalized.isEmpty() ? null : normalized;
    }

    private PromoClaim resolveSelectedPromoClaim(User user, Long selectedPromoClaimId) {
        if (selectedPromoClaimId == null) {
            return null;
        }

        PromoClaim claim = promoClaimRepository.findByIdAndUser(selectedPromoClaimId, user)
                .orElseThrow(() -> new IllegalStateException("Selected promo code could not be found."));

        PromoCodeType promoType = claim.getPromoCode() != null && claim.getPromoCode().getPromoType() != null
                ? claim.getPromoCode().getPromoType()
                : PromoCodeType.TOKEN_CREDIT;
        if (promoType != PromoCodeType.FREE_LISTING) {
            return null;
        }
        if (claim.getRemainingFreeListings() <= 0) {
            throw new IllegalStateException("Selected promo code no longer has available free listings.");
        }
        return claim;
    }

    private Integer normalizedPrice(AddItemRequest request) {
        if (ItemType.DONATE.equals(request.getItemType()) || ItemType.RECYCLE.equals(request.getItemType())) {
            return 0;
        }
        return request.getPrice();
    }

    private boolean allowsListingPromo(ItemType itemType) {
        return !ItemType.RECYCLE.equals(itemType);
    }

    private boolean isRecycle(AddItemRequest request) {
        return ItemType.RECYCLE.equals(request.getItemType());
    }

    private void syncRecyclingRequest(Item item, AddItemRequest request, String status) {
        if (!isRecycle(request)) {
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
        recycling.setItemCondition(normalizedText(request.getRecycleCondition()));
        recycling.setItemCount(request.getRecycleItemCount());
        recycling.setApproximateWeightKg(request.getRecycleApproxWeightKg());
        recycling.setNotes(normalizedText(request.getRecycleNotes()));
        recycling.setCreditsAwarded(Math.max(recycling.getCreditsAwarded(), 0));
        recycling.setStatus(status);
        recyclingRepository.save(recycling);
    }

    private void cancelRecyclingRequestIfPresent(Item item) {
        recyclingRepository.findByItem(item).ifPresent(recycling -> {
            recycling.setStatus("CANCELLED");
            recyclingRepository.save(recycling);
        });
    }

    private String normalizedText(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return normalized.isEmpty() ? null : normalized;
    }
}
