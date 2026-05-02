package com.sattaPatta.Services;

import com.sattaPatta.DTO.Customer.ChatbotInterpreterResult;
import com.sattaPatta.DTO.Customer.ChatbotMessageResponse;
import com.sattaPatta.DTO.Customer.ChatbotProductCardDto;
import com.sattaPatta.Models.ProductView;
import com.sattaPatta.Repositories.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class ChatbotActionService {

    private final ItemRepository itemRepository;

    public ChatbotMessageResponse handle(String rawMessage, ChatbotInterpreterResult interpreted) {
        String intent = interpreted.getIntent() == null ? "unknown" : interpreted.getIntent();
        return switch (intent) {
            case "product_search" -> handleProductSearch(interpreted);
            case "promo_help" -> helpResponse(
                    "Promo codes come in two types. Token-credit promos add tokens directly to your wallet when collected. Free-listing promos waive listing charges automatically when available.",
                    "promo_help",
                    List.of("Show affordable jackets", "How many tokens do I need to list?", "How do I load tokens?")
            );
            case "listing_help" -> helpResponse(
                    "Listings use the current listing token cost from platform settings. If you have an available free-listing promo, no token charge is applied. Otherwise listing tokens are charged from your wallet.",
                    "listing_help",
                    List.of("How do promo codes work?", "How do I load tokens?", "Show cheap jackets")
            );
            case "token_help" -> helpResponse(
                    "Tokens are used for listing costs. Token-credit promos increase your wallet balance immediately when collected, and you can also load more tokens from the wallet page.",
                    "token_help",
                    List.of("Open load tokens page", "How do promo codes work?", "Show affordable jackets")
            );
            case "general_faq" -> helpResponse(
                    "I can help with product search, listing rules, promo codes, and tokens. Ask me things like 'show affordable jackets' or 'how do promo codes work'.",
                    "general_faq",
                    List.of("Show women jackets", "How do promo codes work?", "How many tokens do I need to list?")
            );
            default -> helpResponse(
                    "I can help you find products or explain listings, promos, and tokens. Try asking for something like 'show affordable jackets'.",
                    "unknown",
                    List.of("Show affordable jackets", "How do promo codes work?", "How do I load tokens?")
            );
        };
    }

    private ChatbotMessageResponse handleProductSearch(ChatbotInterpreterResult interpreted) {
        List<ProductView> matches = itemRepository.listStorefrontProductViews().stream()
                .filter(product -> matchesCategory(product, interpreted.getCategory()))
                .filter(product -> matchesGender(product, interpreted.getGender()))
                .filter(product -> matchesPrice(product, interpreted))
                .sorted(resolveComparator(interpreted.getSort()))
                .limit(6)
                .toList();

        if (matches.isEmpty()) {
            return ChatbotMessageResponse.builder()
                    .intent("product_search")
                    .reply("I could not find matching items right now. Try a broader search like jackets, accessories, or a higher price range.")
                    .products(List.of())
                    .suggestions(List.of("Show jackets", "Show women items", "Show new arrivals"))
                    .build();
        }

        String categoryLabel = interpreted.getCategory() == null ? "items" : interpreted.getCategory().toLowerCase(Locale.ROOT);
        String reply = "Here are some " + describePriceTier(interpreted.getPriceTier()) + categoryLabel + " you may like.";
        return ChatbotMessageResponse.builder()
                .intent("product_search")
                .reply(reply)
                .products(matches.stream().map(this::toCard).toList())
                .suggestions(List.of("Show cheaper options", "Show newest items", "Show women jackets"))
                .build();
    }

    private ChatbotMessageResponse helpResponse(String reply, String intent, List<String> suggestions) {
        return ChatbotMessageResponse.builder()
                .intent(intent)
                .reply(reply)
                .products(List.of())
                .suggestions(suggestions)
                .build();
    }

    private ChatbotProductCardDto toCard(ProductView product) {
        return ChatbotProductCardDto.builder()
                .id(product.getId())
                .name(product.getName())
                .priceDisplay(product.getPriceDisplay())
                .image(product.getPrimaryImage())
                .detailUrl(product.getDetailUrl())
                .category(product.getCategory())
                .build();
    }

    private boolean matchesCategory(ProductView product, String category) {
        if (category == null || category.isBlank()) {
            return true;
        }
        String normalizedProduct = normalize(product.getCategory());
        String normalizedRequested = normalize(category);
        return normalizedProduct.contains(normalizedRequested) || normalizedRequested.contains(normalizedProduct);
    }

    private boolean matchesGender(ProductView product, String gender) {
        if (gender == null || gender.isBlank()) {
            return true;
        }
        String normalizedProduct = normalize(product.getGender());
        String normalizedRequested = normalize(gender);
        return normalizedProduct.equals(normalizedRequested)
                || "UNISEX".equals(normalizedProduct)
                || "UNISEX".equals(normalizedRequested);
    }

    private boolean matchesPrice(ProductView product, ChatbotInterpreterResult interpreted) {
        int price = parsePrice(product.getPriceDisplay());
        Integer minPrice = interpreted.getMinPrice();
        Integer maxPrice = interpreted.getMaxPrice();
        if (maxPrice == null && "affordable".equalsIgnoreCase(nullSafe(interpreted.getPriceTier()))) {
            maxPrice = 2500;
        }
        if (minPrice != null && price < minPrice) {
            return false;
        }
        return maxPrice == null || price <= maxPrice;
    }

    private Comparator<ProductView> resolveComparator(String sort) {
        String normalized = nullSafe(sort).toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "price_asc" -> Comparator.comparingInt(product -> parsePrice(product.getPriceDisplay()));
            case "price_desc" -> Comparator.comparingInt((ProductView product) -> parsePrice(product.getPriceDisplay())).reversed();
            case "newest" -> Comparator.comparing(ProductView::getId, Comparator.nullsLast(Long::compareTo)).reversed();
            default -> Comparator.comparing(ProductView::getId, Comparator.nullsLast(Long::compareTo)).reversed();
        };
    }

    private int parsePrice(String priceDisplay) {
        if (priceDisplay == null || priceDisplay.isBlank()) {
            return 0;
        }
        String digits = priceDisplay.replaceAll("[^0-9]", "");
        return digits.isBlank() ? 0 : Integer.parseInt(digits);
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.trim()
                .replace('-', '_')
                .replace(' ', '_')
                .toUpperCase(Locale.ROOT);
    }

    private String describePriceTier(String priceTier) {
        if ("affordable".equalsIgnoreCase(nullSafe(priceTier))) {
            return "affordable ";
        }
        if ("premium".equalsIgnoreCase(nullSafe(priceTier))) {
            return "premium ";
        }
        return "";
    }

    private String nullSafe(String value) {
        return value == null ? "" : value;
    }
}
