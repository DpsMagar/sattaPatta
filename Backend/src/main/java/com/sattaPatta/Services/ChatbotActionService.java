package com.sattaPatta.Services;

import com.sattaPatta.DTO.Customer.ChatbotInterpreterResult;
import com.sattaPatta.DTO.Customer.ChatbotMessageResponse;
import com.sattaPatta.DTO.Customer.ChatbotProductCardDto;
import com.sattaPatta.Models.ProductView;
import com.sattaPatta.Repositories.ItemRepository;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
@Slf4j
@RequiredArgsConstructor
public class ChatbotActionService {

    private final ItemRepository itemRepository;

    public ChatbotMessageResponse handle(String rawMessage, ChatbotInterpreterResult interpreted) {
        String intent = interpreted.getIntent() == null ? "unknown" : interpreted.getIntent();
        String llmReply = defaultReply(interpreted);
        log.info(
                "Chatbot action dispatch: intent={}, rawMessage={}, llmReply={}",
                intent,
                summarize(rawMessage),
                summarize(llmReply)
        );
        return switch (intent) {
            case "greeting" -> helpResponse(
                    llmReply,
                    "greeting",
                    List.of("Show affordable jackets", "How do promo codes work?", "How do I load tokens?")
            );
            case "casual_chat" -> helpResponse(
                    llmReply,
                    "casual_chat",
                    List.of("Show women jackets", "What can you help with?", "How many tokens do I need to list?")
            );
            case "product_search" -> handleProductSearch(interpreted);
            case "promo_help" -> helpResponse(
                    llmReply,
                    "promo_help",
                    List.of("Show affordable jackets", "How many tokens do I need to list?", "How do I load tokens?")
            );
            case "listing_help" -> helpResponse(
                    llmReply,
                    "listing_help",
                    List.of("How do promo codes work?", "How do I load tokens?", "Show cheap jackets")
            );
            case "token_help" -> helpResponse(
                    llmReply,
                    "token_help",
                    List.of("Open load tokens page", "How do promo codes work?", "Show affordable jackets")
            );
            case "general_faq" -> helpResponse(
                    llmReply,
                    "general_faq",
                    List.of("Show women jackets", "How do promo codes work?", "How many tokens do I need to list?")
            );
            default -> helpResponse(
                    llmReply,
                    "unknown",
                    List.of("Show affordable jackets", "How do promo codes work?", "How do I load tokens?")
            );
        };
    }

    private ChatbotMessageResponse handleProductSearch(ChatbotInterpreterResult interpreted) {
        List<ProductView> allProducts = itemRepository.listStorefrontProductViews();
        log.info("Chatbot product search: dbReturned={} products before filtering", allProducts.size());

        List<ProductView> matches = allProducts.stream()
                .filter(product -> matchesCategory(product, interpreted.getCategory()))
                .filter(product -> matchesGender(product, interpreted.getGender()))
                .filter(product -> matchesPrice(product, interpreted))
                .sorted(resolveComparator(interpreted.getSort()))
                .limit(6)
                .toList();

        log.info(
                "Chatbot product search filters: category={}, gender={}, priceTier={}, minPrice={}, maxPrice={}, sort={}, matched={}",
                interpreted.getCategory(),
                interpreted.getGender(),
                interpreted.getPriceTier(),
                interpreted.getMinPrice(),
                interpreted.getMaxPrice(),
                interpreted.getSort(),
                matches.size()
        );

        if (matches.isEmpty()) {
            return ChatbotMessageResponse.builder()
                    .intent("product_search")
                    .reply(noProductReply(interpreted))
                    .products(List.of())
                    .suggestions(noProductSuggestions(interpreted))
                    .build();
        }

        return ChatbotMessageResponse.builder()
                .intent("product_search")
                .reply(productSearchReply(interpreted, matches.size()))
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

    private String defaultReply(ChatbotInterpreterResult interpreted) {
        if (interpreted != null && interpreted.getReply() != null && !interpreted.getReply().isBlank()) {
            return interpreted.getReply();
        }
        return "I can help with products, promos, listings, or tokens.";
    }

    private String productSearchReply(ChatbotInterpreterResult interpreted, int count) {
        String category = displayCategory(interpreted.getCategory());
        String gender = displayGender(interpreted.getGender());
        String price = displayPriceFilter(interpreted);
        return "I found " + count + " " + gender + price + category + " for you.";
    }

    private String noProductReply(ChatbotInterpreterResult interpreted) {
        String category = displayCategory(interpreted.getCategory());
        String gender = displayGender(interpreted.getGender());
        String price = displayPriceFilter(interpreted);
        return "I could not find any " + gender + price + category
                + " right now. Try increasing the budget or removing one filter.";
    }

    private List<String> noProductSuggestions(ChatbotInterpreterResult interpreted) {
        String category = displayCategory(interpreted.getCategory()).trim();
        if (interpreted.getMaxPrice() != null && !category.isBlank()) {
            return List.of("Show " + category, "Show affordable " + category, "Show new arrivals");
        }
        return List.of("Show jackets", "Show women items", "Show new arrivals");
    }

    private String displayCategory(String category) {
        String normalized = normalize(category);
        return switch (normalized) {
            case "JACKET" -> "jackets";
            case "SHOES" -> "shoes";
            case "PANTS" -> "pants";
            case "SHIRT" -> "shirts";
            case "TSHIRT" -> "t-shirts";
            case "SWEATER" -> "sweaters";
            case "DRESS" -> "dresses";
            case "SKIRT" -> "skirts";
            case "ACCESSORY" -> "accessories";
            default -> "items";
        };
    }

    private String displayGender(String gender) {
        String normalized = normalize(gender);
        return switch (normalized) {
            case "FEMALE" -> "women's ";
            case "MALE" -> "men's ";
            case "UNISEX" -> "unisex ";
            default -> "";
        };
    }

    private String displayPriceFilter(ChatbotInterpreterResult interpreted) {
        if (interpreted.getMinPrice() != null && interpreted.getMaxPrice() != null) {
            return "between NPR " + interpreted.getMinPrice() + " and NPR " + interpreted.getMaxPrice() + " ";
        }
        if (interpreted.getMaxPrice() != null) {
            return "under NPR " + interpreted.getMaxPrice() + " ";
        }
        if (interpreted.getMinPrice() != null) {
            return "above NPR " + interpreted.getMinPrice() + " ";
        }
        return describePriceTier(interpreted.getPriceTier());
    }

    private String summarize(String value) {
        if (value == null || value.isBlank()) {
            return "<empty>";
        }
        return value.length() <= 300 ? value : value.substring(0, 300) + "...";
    }
}
