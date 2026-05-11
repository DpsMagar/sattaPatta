package com.sattaPatta.Services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sattaPatta.Config.HuggingFaceProperties;
import com.sattaPatta.DTO.Customer.ChatbotInterpreterResult;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
@RequiredArgsConstructor
public class HuggingFaceInterpreterService {

    private static final Pattern PRICE_PATTERN = Pattern.compile("(under|below|max|less than)\\s*(rs\\.?|npr)?\\s*(\\d{3,6})", Pattern.CASE_INSENSITIVE);
    private static final Pattern MIN_PRICE_PATTERN = Pattern.compile("(above|over|min|more than)\\s*(rs\\.?|npr)?\\s*(\\d{3,6})", Pattern.CASE_INSENSITIVE);
    private static final int MIN_TIMEOUT_MS = 5000;
    private static final int TOO_MANY_REQUESTS = 429;
    private static final int MAX_RATE_LIMIT_RETRY_DELAY_SECONDS = 10;

    private final HuggingFaceProperties huggingFaceProperties;
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper;

    public ChatbotInterpreterResult interpret(String message) {
        if (message == null || message.isBlank()) {
            log.info("Skipping AI interpretation because message was blank");
            return heuristicInterpret("");
        }
        if (!huggingFaceProperties.isEnabled()
                || huggingFaceProperties.getApiKey() == null || huggingFaceProperties.getApiKey().isBlank()
                || huggingFaceProperties.getModelUrl() == null || huggingFaceProperties.getModelUrl().isBlank()) {
            log.info("AI interpreter unavailable: enabled={}, modelUrlConfigured={}, apiKeyConfigured={}",
                    huggingFaceProperties.isEnabled(),
                    hasText(huggingFaceProperties.getModelUrl()),
                    hasText(huggingFaceProperties.getApiKey()));
            return heuristicInterpret(message);
        }

        try {
            log.info("Calling AI provider: endpoint={}, model={}",
                    huggingFaceProperties.getModelUrl(),
                    safeModelName());
            String prompt = buildPrompt(message);
            Map<String, Object> payload = buildPayload(prompt);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(huggingFaceProperties.getModelUrl()))
                    .timeout(Duration.ofMillis(Math.max(huggingFaceProperties.getTimeoutMs(), MIN_TIMEOUT_MS)))
                    .header("Authorization", "Bearer " + huggingFaceProperties.getApiKey())
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(payload)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            String body = response.body();
            log.info("AI provider raw response: endpoint={}, model={}, status={}, body={}",
                    huggingFaceProperties.getModelUrl(),
                    safeModelName(),
                    response.statusCode(),
                    abbreviate(body));

            if (response.statusCode() == TOO_MANY_REQUESTS) {
                int retryDelaySeconds = Math.min(resolveRetryDelaySeconds(response, body), MAX_RATE_LIMIT_RETRY_DELAY_SECONDS);
                if (retryDelaySeconds > 0) {
                    log.warn("AI provider rate limited; retrying once in {} seconds: endpoint={}, model={}",
                            retryDelaySeconds,
                            huggingFaceProperties.getModelUrl(),
                            safeModelName());
                    Thread.sleep(retryDelaySeconds * 1000L);
                    response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                    body = response.body();
                    log.info("AI provider retry response: endpoint={}, model={}, status={}, body={}",
                            huggingFaceProperties.getModelUrl(),
                            safeModelName(),
                            response.statusCode(),
                            abbreviate(body));
                }
            }

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.warn(
                        "AI provider request failed: endpoint={}, model={}, status={}, body={}",
                        huggingFaceProperties.getModelUrl(),
                        safeModelName(),
                        response.statusCode(),
                        abbreviate(body)
                );
                return heuristicInterpret(message);
            }

            String generated = extractGeneratedText(body);
            if (generated == null || generated.isBlank()) {
                log.warn("AI provider response missing generated text: endpoint={}, model={}",
                        huggingFaceProperties.getModelUrl(),
                        safeModelName());
                return heuristicInterpret(message);
            }
            log.info("AI provider generated content: endpoint={}, model={}, content={}",
                    huggingFaceProperties.getModelUrl(),
                    safeModelName(),
                    abbreviate(generated));

            String json = extractJsonObject(generated);
            if (json == null || json.isBlank()) {
                log.warn("AI provider response missing JSON object: endpoint={}, model={}, content={}",
                        huggingFaceProperties.getModelUrl(),
                        safeModelName(),
                        abbreviate(generated));
                return heuristicInterpret(message);
            }

            try {
                ChatbotInterpreterResult parsed = objectMapper.readValue(json, ChatbotInterpreterResult.class);
                log.info("AI interpretation succeeded: endpoint={}, model={}, intent={}, confidence={}",
                        huggingFaceProperties.getModelUrl(),
                        safeModelName(),
                        parsed.getIntent(),
                        parsed.getConfidence());
                return normalize(parsed, message);
            } catch (Exception ex) {
                log.error("Failed to parse AI provider JSON response: endpoint={}, model={}, json={}",
                        huggingFaceProperties.getModelUrl(),
                        safeModelName(),
                        abbreviate(json),
                        ex);
                return heuristicInterpret(message);
            }
        } catch (Exception ex) {
            log.error("AI provider transport failure: endpoint={}, model={}",
                    huggingFaceProperties.getModelUrl(),
                    safeModelName(),
                    ex);
            return heuristicInterpret(message);
        }
    }

    private String buildPrompt(String message) {
        return """
                You are a strict JSON interpreter for a thrift marketplace chatbot.
                Read the user message and return exactly one JSON object.
                Do not wrap the JSON in markdown.
                Do not add explanations.

                Allowed fields:
                reply, intent, category, gender, priceTier, minPrice, maxPrice, sort, questionTopic, confidence

                Allowed intents:
                greeting, casual_chat, product_search, promo_help, listing_help, token_help, general_faq, unknown

                Allowed sort values:
                price_asc, price_desc, newest, relevance

                Allowed priceTier values:
                affordable, mid_range, premium

                Rules:
                - reply must be a short natural response to the user message.
                - Use null for unknown fields.
                - confidence must be a number between 0 and 1.
                - category should be a short uppercase label like JACKET, SHOES, PANTS, SHIRT, TSHIRT, SWEATER, DRESS, SKIRT, ACCESSORY when clear.
                - gender should be FEMALE, MALE, UNISEX, or null.
                - If the user is greeting or making casual conversation, reply naturally and set an appropriate intent.
                - If the user wants products, keep the reply brief and helpful.

                User message: "%s"
                """.formatted(message.replace("\"", "\\\""));
    }

    private Map<String, Object> buildPayload(String prompt) {
        if (usesChatCompletionsApi()) {
            return Map.of(
                    "model", huggingFaceProperties.getModel(),
                    "messages", java.util.List.of(Map.of(
                            "role", "user",
                            "content", prompt
                    )),
                    "temperature", 0.0,
                    "max_tokens", 220,
                    "response_format", Map.of("type", "json_object")
            );
        }

        return Map.of(
                "inputs", prompt,
                "parameters", Map.of(
                        "max_new_tokens", 220,
                        "temperature", 0.0,
                        "do_sample", false,
                        "return_full_text", false
                ),
                "options", Map.of(
                        "wait_for_model", true,
                        "use_cache", false
                )
        );
    }

    private String extractGeneratedText(String body) throws Exception {
        JsonNode root = objectMapper.readTree(body);
        if (root.has("choices") && root.get("choices").isArray() && !root.get("choices").isEmpty()) {
            JsonNode firstChoice = root.get("choices").get(0);
            JsonNode message = firstChoice.get("message");
            if (message != null && message.has("content")) {
                return message.get("content").asText();
            }
        }
        if (root.isArray() && !root.isEmpty()) {
            JsonNode first = root.get(0);
            if (first.has("generated_text")) {
                return first.get("generated_text").asText();
            }
            if (first.isTextual()) {
                return first.asText();
            }
        }
        if (root.has("generated_text")) {
            return root.get("generated_text").asText();
        }
        if (root.isTextual()) {
            return root.asText();
        }
        return body;
    }

    private int resolveRetryDelaySeconds(HttpResponse<String> response, String body) {
        try {
            String retryAfter = response.headers().firstValue("Retry-After").orElse("");
            if (!retryAfter.isBlank()) {
                return Integer.parseInt(retryAfter.trim());
            }
        } catch (Exception ignored) {
            // Fall through to the JSON metadata used by OpenRouter provider errors.
        }
        try {
            JsonNode retryAfterSeconds = objectMapper.readTree(body)
                    .path("error")
                    .path("metadata")
                    .path("retry_after_seconds");
            if (retryAfterSeconds.isNumber()) {
                return Math.max(0, retryAfterSeconds.asInt());
            }
        } catch (Exception ignored) {
            // Use a small default below if no parseable retry hint exists.
        }
        return 3;
    }

    private String extractJsonObject(String text) {
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start < 0 || end <= start) {
            return null;
        }
        return text.substring(start, end + 1);
    }

    private ChatbotInterpreterResult heuristicInterpret(String message) {
        String normalized = message == null ? "" : message.trim().toLowerCase(Locale.ROOT);
        ChatbotInterpreterResult.ChatbotInterpreterResultBuilder builder = ChatbotInterpreterResult.builder()
                .reply("I can help with products, promos, listings, or tokens.")
                .intent("unknown")
                .sort("relevance")
                .confidence(0.55);

        if (containsAny(normalized, "hi", "hello", "hey", "good morning", "good afternoon", "good evening")) {
            builder.reply("Hello. What would you like help with today?");
            builder.intent("greeting").confidence(0.92);
        }
        if (containsAny(normalized, "how are you", "what's up", "whats up", "who are you", "can we talk", "talk to me")) {
            builder.reply("I am here and ready to help. You can talk to me normally or ask about products, promos, listings, or tokens.");
            builder.intent("casual_chat").confidence(0.82);
        }
        if (containsAny(normalized, "jacket", "jackets", "shirt", "shirts", "dress", "dresses", "shoe", "shoes", "accessory", "accessories", "jeans", "pants", "trouser", "trousers")
                || containsAny(normalized, "show", "list", "find", "search")) {
            builder.reply("I understood that you want product recommendations.");
            builder.intent("product_search").confidence(0.72);
        }
        if (containsAny(normalized, "promo", "promocode", "promo code")) {
            builder.reply("I can explain how promo codes work.");
            builder.intent("promo_help").questionTopic("promo_types").confidence(0.7);
        }
        if (containsAny(normalized, "listing", "list item", "post item")) {
            builder.reply("I can help explain how listings and listing charges work.");
            builder.intent("listing_help").questionTopic("listing_cost").confidence(0.7);
        }
        if (containsAny(normalized, "token", "wallet", "load tokens")) {
            builder.reply("I can help with wallet and token questions.");
            builder.intent("token_help").questionTopic("wallet_tokens").confidence(0.7);
        }
        if (containsAny(normalized, "how", "what", "why", "when", "where", "which", "?")
                && "unknown".equals(builder.build().getIntent())) {
            builder.reply("I can help answer that.");
            builder.intent("general_faq").confidence(0.6);
        }

        if (containsAny(normalized, "jacket", "jackets")) {
            builder.category("JACKET");
        } else if (containsAny(normalized, "shoe", "shoes", "sneaker", "sneakers", "boot", "boots")) {
            builder.category("SHOES");
        } else if (containsAny(normalized, "pant", "pants", "trouser", "trousers", "jean", "jeans")) {
            builder.category("PANTS");
        } else if (containsAny(normalized, "shirt", "shirts")) {
            builder.category("SHIRT");
        } else if (containsAny(normalized, "tshirt", "t-shirt", "tee", "tees")) {
            builder.category("TSHIRT");
        } else if (containsAny(normalized, "sweater", "sweaters", "hoodie", "hoodies")) {
            builder.category("SWEATER");
        } else if (containsAny(normalized, "dress", "dresses")) {
            builder.category("DRESS");
        } else if (containsAny(normalized, "skirt", "skirts")) {
            builder.category("SKIRT");
        } else if (containsAny(normalized, "accessory", "accessories")) {
            builder.category("ACCESSORY");
        }

        if (containsAny(normalized, "women", "woman", "girls", "female")) {
            builder.gender("FEMALE");
        } else if (containsAny(normalized, "men", "man", "boys", "male")) {
            builder.gender("MALE");
        } else if (containsAny(normalized, "unisex")) {
            builder.gender("UNISEX");
        }

        if (containsAny(normalized, "cheap", "affordable", "budget", "low price")) {
            builder.priceTier("affordable").sort("price_asc");
        } else if (containsAny(normalized, "premium", "expensive")) {
            builder.priceTier("premium").sort("price_desc");
        }

        if (containsAny(normalized, "latest", "newest", "new arrivals")) {
            builder.sort("newest");
        }

        Matcher maxMatcher = PRICE_PATTERN.matcher(normalized);
        if (maxMatcher.find()) {
            builder.maxPrice(Integer.parseInt(maxMatcher.group(3)));
        }
        Matcher minMatcher = MIN_PRICE_PATTERN.matcher(normalized);
        if (minMatcher.find()) {
            builder.minPrice(Integer.parseInt(minMatcher.group(3)));
        }

        if (containsAny(normalized, "free listing")) {
            builder.questionTopic("free_listing");
        } else if (containsAny(normalized, "token promo", "token credit")) {
            builder.questionTopic("token_credit");
        } else if (containsAny(normalized, "load tokens", "buy tokens")) {
            builder.questionTopic("load_tokens");
        }

        return normalize(builder.build(), message);
    }

    private ChatbotInterpreterResult normalize(ChatbotInterpreterResult result, String message) {
        if (result == null) {
            return heuristicInterpret(message);
        }
        applyDeterministicOverrides(result, message);
        if (result.getIntent() == null || result.getIntent().isBlank()) {
            result.setIntent("unknown");
        }
        if (result.getReply() == null || result.getReply().isBlank()) {
            result.setReply("I can help with products, promos, listings, or tokens.");
        }
        if (result.getSort() == null || result.getSort().isBlank()) {
            result.setSort("relevance");
        }
        if (result.getConfidence() == null) {
            result.setConfidence(0.5);
        }
        return result;
    }

    private void applyDeterministicOverrides(ChatbotInterpreterResult result, String message) {
        String normalized = message == null ? "" : message.trim().toLowerCase(Locale.ROOT);
        String category = extractCategoryFromMessage(normalized);
        if (category != null) {
            result.setCategory(category);
            if ("unknown".equalsIgnoreCase(nullSafe(result.getIntent()))) {
                result.setIntent("product_search");
            }
        }
    }

    private String extractCategoryFromMessage(String normalized) {
        if (containsAny(normalized, "jacket", "jackets")) {
            return "JACKET";
        }
        if (containsAny(normalized, "shoe", "shoes", "sneaker", "sneakers", "boot", "boots")) {
            return "SHOES";
        }
        if (containsAny(normalized, "pant", "pants", "trouser", "trousers", "jean", "jeans")) {
            return "PANTS";
        }
        if (containsAny(normalized, "shirt", "shirts")) {
            return "SHIRT";
        }
        if (containsAny(normalized, "tshirt", "t-shirt", "tee", "tees")) {
            return "TSHIRT";
        }
        if (containsAny(normalized, "sweater", "sweaters", "hoodie", "hoodies")) {
            return "SWEATER";
        }
        if (containsAny(normalized, "dress", "dresses")) {
            return "DRESS";
        }
        if (containsAny(normalized, "skirt", "skirts")) {
            return "SKIRT";
        }
        if (containsAny(normalized, "accessory", "accessories", "bag", "bags", "watch", "watches")) {
            return "ACCESSORY";
        }
        return null;
    }

    private boolean containsAny(String value, String... needles) {
        for (String needle : needles) {
            if (value.contains(needle)) {
                return true;
            }
        }
        return false;
    }

    private String abbreviate(String value) {
        if (value == null || value.isBlank()) {
            return "<empty>";
        }
        return value.length() <= 500 ? value : value.substring(0, 500) + "...";
    }

    private boolean usesChatCompletionsApi() {
        String modelUrl = huggingFaceProperties.getModelUrl();
        if (modelUrl == null || modelUrl.isBlank()) {
            return false;
        }
        return modelUrl.toLowerCase(Locale.ROOT).contains("/chat/completions");
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String safeModelName() {
        return hasText(huggingFaceProperties.getModel()) ? huggingFaceProperties.getModel() : "<none>";
    }

    private String nullSafe(String value) {
        return value == null ? "" : value;
    }
}
