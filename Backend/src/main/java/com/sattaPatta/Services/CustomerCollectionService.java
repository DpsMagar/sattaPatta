package com.sattaPatta.Services;

import com.sattaPatta.DTO.Customer.CollectionItemDto;
import com.sattaPatta.DTO.Customer.CollectionSummaryDto;
import com.sattaPatta.Models.CartItem;
import com.sattaPatta.Models.FavoriteItem;
import com.sattaPatta.Models.Item;
import com.sattaPatta.Models.User;
import com.sattaPatta.Repositories.CartItemRepository;
import com.sattaPatta.Repositories.FavoriteItemRepository;
import com.sattaPatta.Repositories.ItemRepository;
import com.sattaPatta.Repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@Service
@RequiredArgsConstructor
public class CustomerCollectionService {

    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final CartItemRepository cartItemRepository;
    private final FavoriteItemRepository favoriteItemRepository;
    private final ImageStorageService imageStorageService;

    public CollectionSummaryDto getCartSummary() {
        User user = requireCurrentUser();
        List<CollectionItemDto> items = cartItemRepository.findCollectionItemsByUserId(user.getId()).stream()
                .map(this::withResolvedImage)
                .toList();

        int totalCount = items.size();
        int totalAmount = items.stream()
                .mapToInt(ci -> parsePrice(ci.getPriceDisplay()))
                .sum();

        return new CollectionSummaryDto(items, totalCount, formatPrice(totalAmount));
    }

    public CollectionSummaryDto getCartSummaryOrEmpty() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken) {
            return new CollectionSummaryDto(List.of(), 0, formatPrice(0));
        }
        if (userRepository.findByPhone(authentication.getName()).isEmpty()) {
            return new CollectionSummaryDto(List.of(), 0, formatPrice(0));
        }

        return getCartSummary();
    }

    public CollectionSummaryDto getFavoriteSummary() {
        User user = requireCurrentUser();
        List<CollectionItemDto> items = favoriteItemRepository.findCollectionItemsByUserId(user.getId()).stream()
                .map(this::withResolvedImage)
                .toList();

        return new CollectionSummaryDto(items, items.size(), items.size() + " item(s)");
    }

    public CollectionSummaryDto getFavoriteSummaryOrEmpty() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken) {
            return new CollectionSummaryDto(List.of(), 0, "0 item(s)");
        }
        if (userRepository.findByPhone(authentication.getName()).isEmpty()) {
            return new CollectionSummaryDto(List.of(), 0, "0 item(s)");
        }

        return getFavoriteSummary();
    }

    public CollectionSummaryDto addToCart(Long itemId) {
        User user = requireCurrentUser();
        Item item = resolveItem(itemId);

        CartItem cartItem = cartItemRepository.findByUserAndItem(user, item)
                .orElseGet(() -> CartItem.builder()
                        .user(user)
                        .item(item)
                        .quantity(1)
                        .build());

        cartItem.setQuantity(1);
        cartItemRepository.save(cartItem);

        return getCartSummary();
    }

    public CollectionSummaryDto removeFromCart(Long cartItemId) {
        User user = requireCurrentUser();
        if (cartItemId == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Cart item id is required");
        }

        CartItem cartItem = cartItemRepository.findByIdAndUser(cartItemId, user)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Cart item not found"));

        cartItemRepository.delete(cartItem);
        return getCartSummary();
    }

    public CollectionSummaryDto addToFavorite(Long itemId) {
        User user = requireCurrentUser();
        Item item = resolveItem(itemId);

        favoriteItemRepository.findByUserAndItem(user, item)
                .orElseGet(() -> favoriteItemRepository.save(FavoriteItem.builder()
                        .user(user)
                        .item(item)
                        .build()));

        return getFavoriteSummary();
    }

    public CollectionSummaryDto removeFromFavorite(Long favoriteItemId) {
        User user = requireCurrentUser();
        if (favoriteItemId == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Favorite item id is required");
        }

        FavoriteItem favoriteItem = favoriteItemRepository.findByIdAndUser(favoriteItemId, user)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Favorite item not found"));

        favoriteItemRepository.delete(favoriteItem);
        return getFavoriteSummary();
    }

    private Item resolveItem(Long itemId) {
        if (itemId == null) {
            throw new ResponseStatusException(BAD_REQUEST, "Item id is required");
        }

        return itemRepository.findByIdAndIsDeletedFalse(itemId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Item not found"));
    }

    private User requireCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken) {
            throw new ResponseStatusException(UNAUTHORIZED, "Please login");
        }

        return userRepository.findByPhone(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "User session not found"));
    }

    private int safePrice(Integer price) {
        return price == null ? 0 : Math.max(price, 0);
    }

    private int parsePrice(String priceDisplay) {
        if (priceDisplay == null) {
            return 0;
        }
        String normalized = priceDisplay.replace("NPR", "").replaceAll("[^0-9]", "");
        if (normalized.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(normalized);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private String formatPrice(Integer price) {
        return "NPR " + safePrice(price);
    }

    private CollectionItemDto withResolvedImage(CollectionItemDto item) {
        item.setImageUrl(imageStorageService.resolveProductImageUrl(item.getImageUrl()));
        return item;
    }
}
