package com.sattaPatta.Services.admin;

import com.sattaPatta.DTO.Admin.AdminCreateProductRequest;
import com.sattaPatta.DTO.Admin.AdminProductResponse;
import com.sattaPatta.Enums.ItemGender;
import com.sattaPatta.Enums.ItemStatus;
import com.sattaPatta.Enums.ItemType;
import com.sattaPatta.Enums.ProductAction;
import com.sattaPatta.Enums.Role;
import com.sattaPatta.Models.Item;
import com.sattaPatta.Models.User;
import com.sattaPatta.Repositories.ItemRepository;
import com.sattaPatta.Repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminProductService {

    private final ItemRepository itemRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<AdminProductResponse> listProducts() {
        return itemRepository.findByIsDeletedFalseOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public AdminProductResponse createProduct(AdminCreateProductRequest request) {
        User owner = resolveOwner(request.getSellerPhone());

        int normalizedPrice = ItemType.DONATE.equals(request.getListingType()) ? 0 : request.getPrice();

        Item item = Item.builder()
                .user(owner)
                .title(request.getName())
                .category(request.getCategory())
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
    public AdminProductResponse handleAction(Long id, ProductAction action) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        switch (action) {
            case APPROVE -> item.setStatus(ItemStatus.VERIFIED);
            case REJECT -> {
                item.setStatus(ItemStatus.REMOVED);
                item.setIsDeleted(true);
            }
            default -> throw new IllegalArgumentException("Unsupported action");
        }

        Item updated = itemRepository.save(item);
        return toResponse(updated);
    }

    private AdminProductResponse toResponse(Item item) {
        return AdminProductResponse.builder()
                .id(item.getId())
                .title(item.getTitle())
                .category(item.getCategory())
                .gender(item.getGender() != null ? item.getGender().name() : null)
                .primaryImage(item.getPrimaryImage())
                .secondaryImage(item.getSecondaryImage())
                .seller(item.getUser() != null ? item.getUser().getUsername() : "Unknown")
                .listingType(resolveListingType(item))
                .price(item.getPrice())
                .status(item.getStatus() != null ? item.getStatus().name() : ItemStatus.PENDING_VERIFICATION.name())
                .createdAt(item.getCreatedAt())
                .build();
    }

    private String resolveListingType(Item item) {
        if (item.getItemType() != null) {
            return item.getItemType().name();
        }
        return Boolean.TRUE.equals(item.getIsStore()) ? ItemType.SELL.name() : ItemType.DONATE.name();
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

