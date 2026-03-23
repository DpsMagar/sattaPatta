package com.sattaPatta.Services;

import com.sattaPatta.Config.EsewaProperties;
import com.sattaPatta.Enums.PaymentMethod;
import com.sattaPatta.Enums.TransactionStatus;
import com.sattaPatta.Models.PlatformSettings;
import com.sattaPatta.Models.TokenTransaction;
import com.sattaPatta.Models.TokenWallet;
import com.sattaPatta.Models.Transaction;
import com.sattaPatta.Models.User;
import com.sattaPatta.Repositories.PlatformSettingsRepository;
import com.sattaPatta.Repositories.TokenTransactionRepository;
import com.sattaPatta.Repositories.TokenWalletRepository;
import com.sattaPatta.Repositories.TransactionRepository;
import com.sattaPatta.Repositories.UserRepository;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EsewaPaymentService {

    private static final String SIGNED_FIELDS = "total_amount,transaction_uuid,product_code";

    private final EsewaProperties esewaProperties;
    private final PlatformSettingsRepository platformSettingsRepository;
    private final TransactionRepository transactionRepository;
    private final TokenWalletRepository tokenWalletRepository;
    private final TokenTransactionRepository tokenTransactionRepository;
    private final UserRepository userRepository;
    private final tools.jackson.databind.ObjectMapper objectMapper;

    @Transactional
    public EsewaFormData prepareTopUp(int tokenCount, String username) {
        if (!esewaProperties.isEnabled()) {
            throw new IllegalStateException("eSewa is currently disabled.");
        }
        if (tokenCount <= 0) {
            throw new IllegalArgumentException("Token quantity must be greater than zero.");
        }

        PlatformSettings settings = loadSettings();
        if (!settings.isEnableEsewa()) {
            throw new IllegalStateException("eSewa payments are disabled in platform settings.");
        }

        User user = resolveUser(username);
        int totalAmount = Math.multiplyExact(tokenCount, Math.max(settings.getTokenPrice(), 1));

        Transaction transaction = transactionRepository.save(Transaction.builder()
                .buyer(user)
                .item(null)
                .amount(totalAmount)
                .paymentMethod(PaymentMethod.ESEWA)
                .status(TransactionStatus.REQUESTED)
                .build());

        String transactionUuid = "TOK-" + transaction.getId() + "-" + System.currentTimeMillis();
        transaction.setMerchantTransactionUuid(transactionUuid);
        transactionRepository.save(transaction);

        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("amount", String.valueOf(totalAmount));
        fields.put("tax_amount", "0");
        fields.put("total_amount", String.valueOf(totalAmount));
        fields.put("transaction_uuid", transactionUuid);
        fields.put("product_code", esewaProperties.getProductCode());
        fields.put("product_service_charge", "0");
        fields.put("product_delivery_charge", "0");
        fields.put("success_url", esewaProperties.getBaseUrl() + "/wallet/tokens/esewa/success");
        fields.put("failure_url", esewaProperties.getBaseUrl() + "/wallet/tokens/esewa/failure?transaction_uuid=" + transactionUuid);
        fields.put("signed_field_names", SIGNED_FIELDS);
        fields.put("signature", sign(buildSignatureMessage(fields.get("total_amount"), transactionUuid, esewaProperties.getProductCode())));

        return EsewaFormData.builder()
                .formUrl(esewaProperties.getFormUrl())
                .fields(fields)
                .tokenCount(tokenCount)
                .totalAmount(totalAmount)
                .transactionUuid(transactionUuid)
                .build();
    }

    @Transactional
    public void completeTopUp(String encodedData) {
        if (encodedData == null || encodedData.isBlank()) {
            throw new IllegalArgumentException("Missing eSewa response payload.");
        }

        EsewaSuccessPayload payload = decodeSuccessPayload(encodedData);
        Transaction transaction = transactionRepository.findByMerchantTransactionUuid(payload.transactionUuid())
                .orElseThrow(() -> new IllegalStateException("Unable to locate the requested transaction."));

        if (transaction.getStatus() == TransactionStatus.SUCCESS || transaction.getStatus() == TransactionStatus.PAID) {
            return;
        }

        verifySuccessSignature(payload);
        if (!"COMPLETE".equalsIgnoreCase(payload.status())) {
            throw new IllegalStateException("eSewa returned a non-complete transaction status.");
        }
        verifyWithEsewa(payload.transactionUuid(), payload.totalAmount());

        transaction.setStatus(TransactionStatus.SUCCESS);
        transaction.setGatewayReferenceId(payload.transactionCode());
        transactionRepository.save(transaction);

        PlatformSettings settings = loadSettings();
        int tokenPrice = Math.max(settings.getTokenPrice(), 1);
        int tokenCount = transaction.getAmount() / tokenPrice;

        TokenWallet wallet = tokenWalletRepository.findByUser(transaction.getBuyer())
                .orElse(TokenWallet.builder()
                        .user(transaction.getBuyer())
                        .balance(0)
                        .build());
        wallet.setBalance(wallet.getBalance() + tokenCount);
        tokenWalletRepository.save(wallet);

        tokenTransactionRepository.save(TokenTransaction.builder()
                .user(transaction.getBuyer())
                .tokensChanged(tokenCount)
                .reason("PURCHASE_ESEWA")
                .build());
    }

    @Transactional
    public void failTopUp(String transactionUuid) {
        if (transactionUuid == null || transactionUuid.isBlank()) {
            return;
        }
        transactionRepository.findByMerchantTransactionUuid(transactionUuid).ifPresent(transaction -> {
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

    @Builder
    public record EsewaFormData(
            String formUrl,
            Map<String, String> fields,
            int tokenCount,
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
}
