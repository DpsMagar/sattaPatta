package com.sattaPatta.Controller;

import com.sattaPatta.DTO.Customer.CollectionSummaryDto;
import com.sattaPatta.Services.CustomerCollectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;

@RestController
@RequestMapping("/account")
@RequiredArgsConstructor
public class CustomerCollectionController {

    private final CustomerCollectionService customerCollectionService;

    @GetMapping("/cart")
    public CollectionSummaryDto cartSummary() {
        return customerCollectionService.getCartSummary();
    }

    @PostMapping("/cart/items/{itemId}")
    public CollectionSummaryDto addToCart(@PathVariable Long itemId) {
        return customerCollectionService.addToCart(itemId);
    }

    @DeleteMapping("/cart/items/{cartItemId}")
    public CollectionSummaryDto removeFromCart(@PathVariable Long cartItemId) {
        return customerCollectionService.removeFromCart(cartItemId);
    }

    @GetMapping("/favorites")
    public CollectionSummaryDto favoriteSummary() {
        return customerCollectionService.getFavoriteSummary();
    }

    @PostMapping("/favorites/items/{itemId}")
    public CollectionSummaryDto addToFavorites(@PathVariable Long itemId) {
        return customerCollectionService.addToFavorite(itemId);
    }

    @DeleteMapping("/favorites/items/{favoriteItemId}")
    public CollectionSummaryDto removeFromFavorites(@PathVariable Long favoriteItemId) {
        return customerCollectionService.removeFromFavorite(favoriteItemId);
    }
}
