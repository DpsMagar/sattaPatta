package com.sattaPatta.Services;

import com.sattaPatta.Config.KhaltiProperties;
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
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class KhaltiPaymentService {

    private final KhaltiProperties khaltiProperties;
    private final PlatformSettingsRepository platformSettingsRepository;
    private final TransactionRepository transactionRepository;
    private final TokenWalletRepository tokenWalletRepository;
    private final TokenTransactionRepository tokenTransactionRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public KhaltiInitiationResponse prepareTopUp(int tokenCount, String username) {
        if (khaltiProperties.getSecretKey() == null || khaltiProperties.getSecretKey().isBlank()) {
            throw new IllegalStateException("Khalti secret key is not configured.");
        }
        if (tokenCount <= 0) {
            throw new IllegalArgumentException("Token quantity must be greater than zero.");
        }

        PlatformSettings settings = loadSettings();
        if (!settings.isEnableKhalti()) {
            throw new IllegalStateException("Khalti payments are disabled in platform settings.");
        }

        User user = resolveUser(username);
        int totalAmount = Math.multiplyExact(tokenCount, Math.max(settings.getTokenPrice(), 1));

        Transaction transaction = transactionRepository.save(Transaction.builder()
                .buyer(user)
                .item(null)
                .amount(totalAmount)
                .paymentMethod(PaymentMethod.KHALTI)
                .status(TransactionStatus.REQUESTED)
                .build());

        String transactionUuid = "TOK-KHALTI-" + transaction.getId() + "-" + System.currentTimeMillis();
        transaction.setMerchantTransactionUuid(transactionUuid);
        transactionRepository.save(transaction);

        Map<String, Object> payload = Map.of(
                "return_url", khaltiProperties.getBaseUrl() + "/wallet/tokens/khalti/callback",
                "website_url", khaltiProperties.getWebsiteUrl(),
                "amount", Math.multiplyExact(totalAmount, 100),
                "purchase_order_id", transactionUuid,
                "purchase_order_name", tokenCount + " wallet tokens",
                "customer_info", Map.of(
                        "name", user.getUsername(),
                        "email", user.getEmail(),
                        "phone", user.getPhone()
                )
        );

        JsonNode responseNode = postJson(khaltiProperties.getInitiateUrl(), payload);
        String paymentUrl = responseNode.path("payment_url").asText("");
        String pidx = responseNode.path("pidx").asText("");
        if (paymentUrl.isBlank() || pidx.isBlank()) {
            throw new IllegalStateException("Khalti did not return a valid payment session.");
        }

        return KhaltiInitiationResponse.builder()
                .paymentUrl(paymentUrl)
                .pidx(pidx)
                .transactionUuid(transactionUuid)
                .tokenCount(tokenCount)
                .totalAmount(totalAmount)
                .build();
    }

    @Transactional
    public void completeTopUp(String pidx, String status, String purchaseOrderId) {
        if (purchaseOrderId == null || purchaseOrderId.isBlank()) {
            throw new IllegalArgumentException("Missing Khalti purchase order reference.");
        }

        Transaction transaction = transactionRepository.findByMerchantTransactionUuid(purchaseOrderId)
                .orElseThrow(() -> new IllegalStateException("Unable to locate the requested transaction."));

        if (transaction.getStatus() == TransactionStatus.SUCCESS || transaction.getStatus() == TransactionStatus.PAID) {
            return;
        }

        if (pidx == null || pidx.isBlank()) {
            markFailed(transaction);
            throw new IllegalStateException("Missing Khalti payment session.");
        }

        JsonNode lookupNode = postJson(khaltiProperties.getLookupUrl(), Map.of("pidx", pidx));
        String lookupStatus = lookupNode.path("status").asText("");
        long totalAmountInPaisa = lookupNode.path("total_amount").asLong(-1);
        String transactionId = lookupNode.path("transaction_id").asText("");

        if (totalAmountInPaisa != (long) transaction.getAmount() * 100L) {
            markFailed(transaction);
            throw new IllegalStateException("Khalti payment amount verification failed.");
        }

        if ("Completed".equalsIgnoreCase(lookupStatus)) {
            transaction.setStatus(TransactionStatus.SUCCESS);
            transaction.setGatewayReferenceId(transactionId.isBlank() ? pidx : transactionId);
            transactionRepository.save(transaction);
            creditWallet(transaction);
            return;
        }

        if (!"Pending".equalsIgnoreCase(lookupStatus) && !"Initiated".equalsIgnoreCase(lookupStatus)) {
            markFailed(transaction);
        }

        String resolvedStatus = !lookupStatus.isBlank() ? lookupStatus : status;
        if ("Pending".equalsIgnoreCase(resolvedStatus) || "Initiated".equalsIgnoreCase(resolvedStatus)) {
            throw new IllegalStateException("Khalti payment is still pending verification.");
        }
        throw new IllegalStateException("Khalti payment was cancelled or failed.");
    }

    private void creditWallet(Transaction transaction) {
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
                .reason("PURCHASE_KHALTI")
                .build());
    }

    private JsonNode postJson(String url, Map<String, ?> payload) {
        try {
            String body = objectMapper.writeValueAsString(payload);
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .header("Authorization", "Key " + khaltiProperties.getSecretKey())
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode node = objectMapper.readTree(response.body());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                String detail = node.path("detail").asText("").trim();
                throw new IllegalStateException(detail.isBlank() ? "Khalti request failed." : detail);
            }
            return node;
        } catch (IllegalStateException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to connect to Khalti right now.", ex);
        }
    }

    private void markFailed(Transaction transaction) {
        if (transaction.getStatus() != TransactionStatus.SUCCESS && transaction.getStatus() != TransactionStatus.PAID) {
            transaction.setStatus(TransactionStatus.FAILED);
            transactionRepository.save(transaction);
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
    public record KhaltiInitiationResponse(
            String paymentUrl,
            String pidx,
            String transactionUuid,
            int tokenCount,
            int totalAmount
    ) {
    }
}
