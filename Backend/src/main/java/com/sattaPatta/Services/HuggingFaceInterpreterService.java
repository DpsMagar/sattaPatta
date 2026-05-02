package com.sattaPatta.Services;

import com.sattaPatta.Config.HuggingFaceProperties;
import com.sattaPatta.DTO.Customer.ChatbotInterpreterResult;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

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

    private final HuggingFaceProperties huggingFaceProperties;
    private final ObjectMapper objectMapper;

    public ChatbotInterpreterResult interpret(String message) {
        if (message == null || message.isBlank()) {
            log.debug("Chatbot message was blank. Falling back to heuristic interpreter.");
            return heuristicInterpret("");
        }
        if (!huggingFaceProperties.isEnabled()
                || huggingFaceProperties.getApiKey() == null || huggingFaceProperties.getApiKey().isBlank()
                || huggingFaceProperties.getModelUrl() == null || huggingFaceProperties.getModelUrl().isBlank()) {
            log.info("Hugging Face interpreter is disabled or not configured. Using heuristic fallback.");
            return heuristicInterpret(message);
        }

        try {
            log.debug("Sending chatbot message to Hugging Face interpreter. modelUrl={}", huggingFaceProperties.getModelUrl());
            String prompt = buildPrompt(message);
            Map<String, Object> payload = Map.of(
                    "inputs", prompt,
                    "parameters", Map.of(
                            "max_new_tokens", 220,
                            "temperature", 0.0,
                            "do_sample", false,
                            "return_full_text", false
                    )
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(huggingFaceProperties.getModelUrl()))
                    .timeout(Duration.ofMillis(Math.max(huggingFaceProperties.getTimeoutMs(), 5000)))
                    .header("Authorization", "Bearer " + huggingFaceProperties.getApiKey())
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(payload)))
                    .build();

            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("This is the response "+ response);

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.warn("Hugging Face returned non-success status {}. Using heuristic fallback.", response.statusCode());
                return heuristicInterpret(message);
            }

            String body = response.body();
            String generated = extractGeneratedText(body);
            if (generated == null || generated.isBlank()) {
                log.warn("Hugging Face response did not contain generated text. Using heuristic fallback.");
                return heuristicInterpret(message);
            }

            String json = extractJsonObject(generated);
            if (json == null || json.isBlank()) {
                log.warn("Hugging Face response did not contain a valid JSON object. Using heuristic fallback.");
                return heuristicInterpret(message);
            }

            try {
                ChatbotInterpreterResult parsed = objectMapper.readValue(json, ChatbotInterpreterResult.class);
                log.debug("Hugging Face interpretation completed successfully.");
                return normalize(parsed, message);
            } catch (Exception ex) {
                log.error("Failed to parse Hugging Face JSON response. Using heuristic fallback.", ex);
                return heuristicInterpret(message);
            }
        } catch (Exception ex) {
            log.error("Hugging Face request failed. Using heuristic fallback.", ex);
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
                intent, category, gender, priceTier, minPrice, maxPrice, sort, questionTopic, confidence

                Allowed intents:
                product_search, promo_help, listing_help, token_help, general_faq, unknown

                Allowed sort values:
                price_asc, price_desc, newest, relevance

                Allowed priceTier values:
                affordable, mid_range, premium

                Rules:
                - Use null for unknown fields.
                - confidence must be a number between 0 and 1.
                - category should be a short uppercase label like JACKET, SHOE, DRESS, ACCESSORY when clear.
                - gender should be FEMALE, MALE, UNISEX, or null.

                User message: "%s"
                """.formatted(message.replace("\"", "\\\""));
    }

    private String extractGeneratedText(String body) throws Exception {
        JsonNode root = objectMapper.readTree(body);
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
                .intent("unknown")
                .sort("relevance")
                .confidence(0.55);

        if (containsAny(normalized, "jacket", "jackets", "shirt", "shirts", "dress", "dresses", "shoe", "shoes", "accessory", "accessories", "jeans", "pants", "trouser", "trousers")
                || containsAny(normalized, "show", "list", "find", "search")) {
            builder.intent("product_search").confidence(0.72);
        }
        if (containsAny(normalized, "promo", "promocode", "promo code")) {
            builder.intent("promo_help").questionTopic("promo_types").confidence(0.7);
        }
        if (containsAny(normalized, "listing", "list item", "post item")) {
            builder.intent("listing_help").questionTopic("listing_cost").confidence(0.7);
        }
        if (containsAny(normalized, "token", "wallet", "load tokens")) {
            builder.intent("token_help").questionTopic("wallet_tokens").confidence(0.7);
        }
        if (containsAny(normalized, "how", "what", "why", "when") && "unknown".equals(builder.build().getIntent())) {
            builder.intent("general_faq").confidence(0.6);
        }

        if (containsAny(normalized, "jacket", "jackets")) {
            builder.category("JACKET");
        } else if (containsAny(normalized, "shoe", "shoes")) {
            builder.category("SHOE");
        } else if (containsAny(normalized, "dress", "dresses")) {
            builder.category("DRESS");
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
        if (result.getIntent() == null || result.getIntent().isBlank()) {
            result.setIntent("unknown");
        }
        if (result.getSort() == null || result.getSort().isBlank()) {
            result.setSort("relevance");
        }
        if (result.getConfidence() == null) {
            result.setConfidence(0.5);
        }
        return result;
    }

    private boolean containsAny(String value, String... needles) {
        for (String needle : needles) {
            if (value.contains(needle)) {
                return true;
            }
        }
        return false;
    }
}
