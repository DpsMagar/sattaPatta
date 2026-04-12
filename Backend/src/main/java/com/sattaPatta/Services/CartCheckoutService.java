package com.sattaPatta.Services;

import com.sattaPatta.Config.EsewaProperties;
import com.sattaPatta.DTO.Customer.CartCheckoutRequest;
import com.sattaPatta.Enums.ItemStatus;
import com.sattaPatta.Enums.PaymentMethod;
import com.sattaPatta.Enums.TransactionStatus;
import com.sattaPatta.Models.CartItem;
import com.sattaPatta.Models.Item;
import com.sattaPatta.Models.PlatformSettings;
import com.sattaPatta.Models.Transaction;
import com.sattaPatta.Models.User;
import com.sattaPatta.Repositories.CartItemRepository;
import com.sattaPatta.Repositories.PlatformSettingsRepository;
import com.sattaPatta.Repositories.TransactionRepository;
import com.sattaPatta.Repositories.UserRepository;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.util.UriComponentsBuilder;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CartCheckoutService {

    private static final String SIGNED_FIELDS = "total_amount,transaction_uuid,product_code";
    private static final DateTimeFormatter RECEIPT_DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private final EsewaProperties esewaProperties;
    private final PlatformSettingsRepository platformSettingsRepository;
    private final TransactionRepository transactionRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public EsewaFormData prepareEsewaCheckout(CartCheckoutRequest request, String username) {
        if (request.getPaymentMethod() != PaymentMethod.ESEWA) {
            throw new IllegalArgumentException("Only eSewa checkout is available right now.");
        }

        PlatformSettings settings = loadSettings();
        if (!settings.isEnableEsewa()) {
            throw new IllegalStateException("eSewa payments are disabled in platform settings.");
        }

        User user = resolveUser(username);
        List<CartItem> availableCartItems = cartItemRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .filter(cartItem -> cartItem.getItem() != null)
                .filter(cartItem -> cartItem.getItem().getStatus() == ItemStatus.VERIFIED)
                .filter(cartItem -> !Boolean.TRUE.equals(cartItem.getItem().getIsDeleted()))
                .toList();

        if (availableCartItems.isEmpty()) {
            throw new IllegalStateException("Your cart has no available items for checkout.");
        }

        int totalAmount = availableCartItems.stream()
                .map(CartItem::getItem)
                .map(Item::getPrice)
                .filter(price -> price != null && price > 0)
                .reduce(0, Math::addExact);

        if (totalAmount <= 0) {
            throw new IllegalStateException("Unable to calculate the checkout total.");
        }

        String sessionUuid = "CART-" + user.getId() + "-" + System.currentTimeMillis();
        for (CartItem cartItem : availableCartItems) {
            Item item = cartItem.getItem();
            Transaction transaction = transactionRepository.findByBuyerAndItem(user, item)
                    .orElseGet(() -> Transaction.builder()
                            .buyer(user)
                            .item(item)
                            .build());

            transaction.setAmount(item.getPrice());
            transaction.setMerchantTransactionUuid(null);
            transaction.setCheckoutSessionUuid(sessionUuid);
            transaction.setGatewayReferenceId(null);
            transaction.setCustomerName(request.getFullName().trim());
            transaction.setCustomerPhone(request.getMobileNumber().trim());
            transaction.setDeliveryAddress(request.getDeliveryAddress().trim());
            transaction.setDeliveryNote(normalizeOptional(request.getDeliveryNote()));
            transaction.setPaymentMethod(PaymentMethod.ESEWA);
            transaction.setStatus(TransactionStatus.REQUESTED);
            transactionRepository.save(transaction);
        }

        Transaction bundleTransaction = transactionRepository.save(Transaction.builder()
                .buyer(user)
                .item(null)
                .amount(totalAmount)
                .merchantTransactionUuid(sessionUuid)
                .checkoutSessionUuid(sessionUuid)
                .paymentMethod(PaymentMethod.ESEWA)
                .status(TransactionStatus.REQUESTED)
                .customerName(request.getFullName().trim())
                .customerPhone(request.getMobileNumber().trim())
                .deliveryAddress(request.getDeliveryAddress().trim())
                .deliveryNote(normalizeOptional(request.getDeliveryNote()))
                .build());

        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("amount", String.valueOf(totalAmount));
        fields.put("tax_amount", "0");
        fields.put("total_amount", String.valueOf(totalAmount));
        fields.put("transaction_uuid", sessionUuid);
        fields.put("product_code", esewaProperties.getProductCode());
        fields.put("product_service_charge", "0");
        fields.put("product_delivery_charge", "0");
        fields.put("success_url", esewaProperties.getBaseUrl() + "/checkout/esewa/success");
        fields.put("failure_url", esewaProperties.getBaseUrl() + "/checkout/esewa/failure?transaction_uuid=" + sessionUuid);
        fields.put("signed_field_names", SIGNED_FIELDS);
        fields.put("signature", sign(buildSignatureMessage(fields.get("total_amount"), sessionUuid, esewaProperties.getProductCode())));

        return EsewaFormData.builder()
                .formUrl(esewaProperties.getFormUrl())
                .fields(fields)
                .totalAmount(totalAmount)
                .transactionUuid(bundleTransaction.getMerchantTransactionUuid())
                .build();
    }

    @Transactional
    public String completeCheckout(String encodedData) {
        if (encodedData == null || encodedData.isBlank()) {
            throw new IllegalArgumentException("Missing eSewa response payload.");
        }

        EsewaSuccessPayload payload = decodeSuccessPayload(encodedData);
        Transaction bundleTransaction = transactionRepository.findByMerchantTransactionUuid(payload.transactionUuid())
                .orElseThrow(() -> new IllegalStateException("Unable to locate the requested checkout session."));

        if (bundleTransaction.getStatus() == TransactionStatus.SUCCESS || bundleTransaction.getStatus() == TransactionStatus.PAID) {
            return bundleTransaction.getCheckoutSessionUuid();
        }

        verifySuccessSignature(payload);
        if (!"COMPLETE".equalsIgnoreCase(payload.status())) {
            throw new IllegalStateException("eSewa returned a non-complete transaction status.");
        }
        verifyWithEsewa(payload.transactionUuid(), payload.totalAmount());

        List<Transaction> sessionTransactions = transactionRepository.findAllByCheckoutSessionUuid(payload.transactionUuid());
        List<Item> purchasedItems = sessionTransactions.stream()
                .map(Transaction::getItem)
                .filter(item -> item != null)
                .toList();

        if (purchasedItems.isEmpty()) {
            throw new IllegalStateException("No cart items were attached to this checkout session.");
        }

        for (Transaction transaction : sessionTransactions) {
            transaction.setStatus(TransactionStatus.SUCCESS);
            transaction.setGatewayReferenceId(payload.transactionCode());
            transactionRepository.save(transaction);

            Item item = transaction.getItem();
            if (item != null && item.getStatus() != ItemStatus.SOLD) {
                item.setStatus(ItemStatus.SOLD);
            }
        }

        cartItemRepository.deleteByUserAndItemIn(bundleTransaction.getBuyer(), purchasedItems);
        return bundleTransaction.getCheckoutSessionUuid();
    }

    @Transactional(readOnly = true)
    public CheckoutReceiptView getCheckoutReceipt(String sessionUuid, String username) {
        if (sessionUuid == null || sessionUuid.isBlank()) {
            throw new IllegalArgumentException("Missing checkout receipt id.");
        }

        User user = resolveUser(username);
        List<Transaction> sessionTransactions = transactionRepository.findAllByCheckoutSessionUuidOrderByCreatedAtAsc(sessionUuid);
        if (sessionTransactions.isEmpty()) {
            throw new IllegalStateException("The requested receipt could not be found.");
        }

        Transaction bundleTransaction = sessionTransactions.stream()
                .filter(transaction -> transaction.getItem() == null)
                .findFirst()
                .orElse(sessionTransactions.get(0));

        if (bundleTransaction.getBuyer() == null || !bundleTransaction.getBuyer().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have access to this receipt.");
        }

        List<CheckoutReceiptLine> items = sessionTransactions.stream()
                .filter(transaction -> transaction.getItem() != null)
                .sorted(Comparator.comparing(Transaction::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(transaction -> {
                    Item item = transaction.getItem();
                    return new CheckoutReceiptLine(
                            item.getId(),
                            item.getTitle(),
                            displayAmount(transaction.getAmount()),
                            item.getUser() != null && item.getUser().getUsername() != null && !item.getUser().getUsername().isBlank()
                                    ? item.getUser().getUsername()
                                    : "Community Seller",
                            buildItemImageUrl(item),
                            item.getCategoryDisplay()
                    );
                })
                .toList();

        String paymentReference = firstNonBlank(
                bundleTransaction.getGatewayReferenceId(),
                sessionTransactions.stream().map(Transaction::getGatewayReferenceId).filter(value -> value != null && !value.isBlank()).findFirst().orElse(null)
        );

        return new CheckoutReceiptView(
                bundleTransaction.getCheckoutSessionUuid(),
                bundleTransaction.getMerchantTransactionUuid() != null ? bundleTransaction.getMerchantTransactionUuid() : sessionUuid,
                bundleTransaction.getCreatedAt(),
                formatReceiptDate(bundleTransaction.getCreatedAt()),
                bundleTransaction.getStatus() != null ? bundleTransaction.getStatus().name() : "SUCCESS",
                displayAmount(bundleTransaction.getAmount()),
                bundleTransaction.getCustomerName(),
                bundleTransaction.getCustomerPhone(),
                bundleTransaction.getDeliveryAddress(),
                bundleTransaction.getDeliveryNote(),
                paymentReference,
                items
        );
    }

    @Transactional
    public void failCheckout(String transactionUuid) {
        if (transactionUuid == null || transactionUuid.isBlank()) {
            return;
        }

        transactionRepository.findAllByCheckoutSessionUuid(transactionUuid).forEach(transaction -> {
            if (transaction.getStatus() != TransactionStatus.SUCCESS && transaction.getStatus() != TransactionStatus.PAID) {
                transaction.setStatus(TransactionStatus.FAILED);
                transactionRepository.save(transaction);
            }
        });
    }

    private void verifySuccessSignature(EsewaSuccessPayload payload) {
        String message = buildSuccessSignatureMessage(payload);
        String expected = sign(message);
        if (!expected.equals(payload.signature())) {
            throw new IllegalStateException("Invalid eSewa response signature.");
        }
    }

    private void verifyWithEsewa(String transactionUuid, String totalAmount) {
        try {
            URI uri = UriComponentsBuilder.fromUriString(esewaProperties.getStatusUrl())
                    .queryParam("product_code", esewaProperties.getProductCode())
                    .queryParam("total_amount", totalAmount)
                    .queryParam("transaction_uuid", transactionUuid)
                    .build(true)
                    .toUri();

            HttpRequest request = HttpRequest.newBuilder(uri).GET().build();
            HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode jsonNode = objectMapper.readTree(response.body());
            String status = jsonNode.path("status").asText("");
            if (!"COMPLETE".equalsIgnoreCase(status)) {
                throw new IllegalStateException("eSewa payment verification failed.");
            }
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to verify eSewa payment status.", ex);
        }
    }

    private EsewaSuccessPayload decodeSuccessPayload(String encodedData) {
        try {
            String decoded = new String(Base64.getDecoder().decode(encodedData), StandardCharsets.UTF_8);
            JsonNode jsonNode = objectMapper.readTree(decoded);
            return new EsewaSuccessPayload(
                    jsonNode.path("transaction_code").asText(""),
                    jsonNode.path("status").asText(""),
                    jsonNode.path("total_amount").asText(""),
                    jsonNode.path("transaction_uuid").asText(""),
                    jsonNode.path("product_code").asText(""),
                    jsonNode.path("signed_field_names").asText(""),
                    jsonNode.path("signature").asText("")
            );
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to decode eSewa response payload.", ex);
        }
    }

    private String buildSignatureMessage(String totalAmount, String transactionUuid, String productCode) {
        return "total_amount=" + totalAmount
                + ",transaction_uuid=" + transactionUuid
                + ",product_code=" + productCode;
    }

    private String buildSuccessSignatureMessage(EsewaSuccessPayload payload) {
        String signedFieldNames = payload.signedFieldNames();
        if (signedFieldNames == null || signedFieldNames.isBlank()) {
            throw new IllegalStateException("Missing signed field names in eSewa response.");
        }

        Map<String, String> values = Map.of(
                "transaction_code", payload.transactionCode(),
                "status", payload.status(),
                "total_amount", payload.totalAmount(),
                "transaction_uuid", payload.transactionUuid(),
                "product_code", payload.productCode(),
                "signed_field_names", payload.signedFieldNames()
        );

        StringBuilder builder = new StringBuilder();
        for (String fieldName : signedFieldNames.split(",")) {
            String trimmed = fieldName.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String value = values.get(trimmed);
            if (value == null) {
                throw new IllegalStateException("Unexpected signed field in eSewa response: " + trimmed);
            }
            if (!builder.isEmpty()) {
                builder.append(",");
            }
            builder.append(trimmed).append("=").append(value);
        }
        return builder.toString();
    }

    private String sign(String message) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(esewaProperties.getSecretKey().getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getEncoder().encodeToString(mac.doFinal(message.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to sign the eSewa request.", ex);
        }
    }

    private PlatformSettings loadSettings() {
        return platformSettingsRepository.findTopByOrderByIdAsc()
                .orElseGet(() -> platformSettingsRepository.save(PlatformSettings.builder()
                        .tokenPrice(100)
                        .tokensPerListing(1)
                        .boostCost(2)
                        .enableEsewa(true)
                        .enableKhalti(true)
                        .enableBankTransfer(true)
                        .platformName("SattaPatta")
                        .supportEmail("support@sattapatta.com")
                        .defaultTimezone("Asia/Kathmandu")
                        .logRetentionDays(45)
                        .emailErrorAlerts(true)
                        .build()));
    }

    private User resolveUser(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalStateException("You need to be logged in to continue.");
        }
        return userRepository.findByPhone(username)
                .orElseThrow(() -> new IllegalStateException("Your account could not be found."));
    }

    private String normalizeOptional(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String displayAmount(Integer amount) {
        return "NPR " + (amount == null ? 0 : amount);
    }

    private String buildItemImageUrl(Item item) {
        if (item == null || item.getPrimaryImage() == null || item.getPrimaryImage().isBlank()) {
            return "/images/product-01.jpg";
        }
        return "/images/uploads/" + item.getPrimaryImage();
    }

    private String firstNonBlank(String primary, String fallback) {
        if (primary != null && !primary.isBlank()) {
            return primary;
        }
        return fallback;
    }

    private String formatReceiptDate(LocalDateTime paidAt) {
        if (paidAt == null) {
            return "-";
        }
        return paidAt.format(RECEIPT_DATE_FORMAT);
    }

    @Builder
    public record EsewaFormData(
            String formUrl,
            Map<String, String> fields,
            int totalAmount,
            String transactionUuid
    ) {
    }

    private record EsewaSuccessPayload(
            String transactionCode,
            String status,
            String totalAmount,
            String transactionUuid,
            String productCode,
            String signedFieldNames,
            String signature
    ) {
    }

    public record CheckoutReceiptView(
            String sessionUuid,
            String receiptNumber,
            LocalDateTime paidAt,
            String paidAtDisplay,
            String paymentStatus,
            String totalAmountDisplay,
            String customerName,
            String customerPhone,
            String deliveryAddress,
            String deliveryNote,
            String paymentReference,
            List<CheckoutReceiptLine> items
    ) {
    }

    public record CheckoutReceiptLine(
            Long itemId,
            String itemName,
            String amountDisplay,
            String sellerName,
            String imageUrl,
            String category
    ) {
    }
}
