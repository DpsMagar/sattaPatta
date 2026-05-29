package com.sattaPatta.Services;

import com.sattaPatta.DTO.Item.AddItemRequest;
import com.sattaPatta.Enums.ItemCategory;
import com.sattaPatta.Enums.ItemStatus;
import com.sattaPatta.Enums.ItemType;
import com.sattaPatta.Enums.PromoCodeType;
import com.sattaPatta.Models.Item;
import com.sattaPatta.Models.PromoClaim;
import com.sattaPatta.Models.User;
import com.sattaPatta.Repositories.ItemRepository;
import com.sattaPatta.Repositories.PromoClaimRepository;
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
    private final ImageStorageService imageStorageService;

    public Item createItem(AddItemRequest request) {
        User user = resolveCurrentUser();

        String primaryImage = storeImage(request.getPrimaryImageFile(), user, true);
        String secondaryImage = storeImage(request.getSecondaryImageFile(), user, false);

        Integer normalizedPrice = ItemType.DONATE.equals(request.getItemType()) ? 0 : request.getPrice();
        PromoClaim selectedPromoClaim = resolveSelectedPromoClaim(user, request.getSelectedPromoClaimId());

        Item item = Item.builder()
                .user(user)
                .title(request.getTitle())
                .description(request.getDescription())
                .price(normalizedPrice)
                .category(request.getCategory())
                .customCategory(resolveCustomCategory(request.getCategory(), request.getCustomCategory()))
                .gender(request.getGender())
                .itemAge(request.getItemAge())
                .itemType(request.getItemType())
                .status(ItemStatus.PENDING_VERIFICATION)
                .isStore(ItemType.SELL.equals(request.getItemType()))
                .isDeleted(false)
                .selectedPromoClaim(selectedPromoClaim)
                .primaryImage(primaryImage)
                .secondaryImage(secondaryImage)
                .build();

        return itemRepository.save(item);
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
        Integer normalizedPrice = ItemType.DONATE.equals(request.getItemType()) ? 0 : request.getPrice();
        PromoClaim selectedPromoClaim = resolveSelectedPromoClaim(user, request.getSelectedPromoClaimId());

        item.setTitle(request.getTitle());
        item.setDescription(request.getDescription());
        item.setPrice(normalizedPrice);
        item.setCategory(request.getCategory());
        item.setCustomCategory(resolveCustomCategory(request.getCategory(), request.getCustomCategory()));
        item.setGender(request.getGender());
        item.setItemAge(request.getItemAge());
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

        return itemRepository.save(item);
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
}
