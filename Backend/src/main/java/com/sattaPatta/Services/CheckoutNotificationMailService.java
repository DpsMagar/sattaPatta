package com.sattaPatta.Services;

import com.sattaPatta.Models.Item;
import com.sattaPatta.Models.Transaction;
import com.sattaPatta.Models.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CheckoutNotificationMailService {

    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Value("${app.mail.from:}")
    private String appMailFrom;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    public void sendPaymentSuccessNotifications(Transaction bundleTransaction, List<Transaction> itemTransactions) {
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        String fromAddress = resolveFromAddress();
        if (mailSender == null || fromAddress.isBlank()) {
            log.warn("Checkout notification emails skipped because mail is not configured. mailSenderConfigured={}, fromConfigured={}",
                    mailSender != null, !fromAddress.isBlank());
            return;
        }

        sendBuyerEmail(mailSender, fromAddress, bundleTransaction, itemTransactions);
        itemTransactions.forEach(transaction -> sendSellerEmail(mailSender, fromAddress, bundleTransaction, transaction));
    }

    private void sendBuyerEmail(JavaMailSender mailSender, String fromAddress, Transaction bundleTransaction, List<Transaction> itemTransactions) {
        User buyer = bundleTransaction.getBuyer();
        if (!hasVerifiedEmail(buyer)) {
            log.info("Buyer checkout email skipped because email is not verified. userId={}", buyer != null ? buyer.getId() : null);
            return;
        }

        String buyerName = firstNonBlank(bundleTransaction.getCustomerName(), buyer.getUsername());
        String itemSummary = buildBuyerItemSummary(itemTransactions);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(buyer.getEmail().trim());
        message.setSubject("Payment received for your SattaPatta order");
        message.setText("""
                Hi %s,

                Thank you for your purchase. We have received your payment for the following SattaPatta order:

                %s

                Receipt: %s
                Payment reference: %s
                Delivery address: %s

                Our team will review the order and contact you soon with the next steps for delivery coordination.

                Thank you for shopping with SattaPatta.

                Regards,
                SattaPatta Team
                """.formatted(
                buyerName,
                itemSummary,
                firstNonBlank(bundleTransaction.getMerchantTransactionUuid(), bundleTransaction.getCheckoutSessionUuid()),
                firstNonBlank(bundleTransaction.getGatewayReferenceId(), "Reference unavailable"),
                firstNonBlank(bundleTransaction.getDeliveryAddress(), "Delivery address unavailable")
        ));

        trySend(mailSender, message, "buyer", buyer.getEmail());
    }

    private void sendSellerEmail(JavaMailSender mailSender, String fromAddress, Transaction bundleTransaction, Transaction itemTransaction) {
        Item item = itemTransaction.getItem();
        User seller = item != null ? item.getUser() : null;
        if (!hasVerifiedEmail(seller)) {
            log.info("Seller checkout email skipped because email is not verified. itemId={}, sellerId={}",
                    item != null ? item.getId() : null, seller != null ? seller.getId() : null);
            return;
        }

        String buyerName = firstNonBlank(bundleTransaction.getCustomerName(),
                bundleTransaction.getBuyer() != null ? bundleTransaction.getBuyer().getUsername() : "the buyer");

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(seller.getEmail().trim());
        message.setSubject("Your SattaPatta item has been purchased");
        message.setText("""
                Hi %s,

                Your item "%s" has been purchased by %s.

                Receipt: %s
                Sale amount: %s

                Our team will contact you soon to coordinate the delivery and handover process. Please keep the item ready and wait for further instructions from SattaPatta.

                Thank you for selling with SattaPatta.

                Regards,
                SattaPatta Team
                """.formatted(
                firstNonBlank(seller.getUsername(), "Seller"),
                item != null ? item.getTitle() : "your listed item",
                buyerName,
                firstNonBlank(bundleTransaction.getMerchantTransactionUuid(), bundleTransaction.getCheckoutSessionUuid()),
                displayAmount(itemTransaction.getAmount())
        ));

        trySend(mailSender, message, "seller", seller.getEmail());
    }

    private void trySend(JavaMailSender mailSender, SimpleMailMessage message, String recipientType, String recipientEmail) {
        try {
            mailSender.send(message);
            log.info("Checkout {} notification email sent. recipient={}", recipientType, maskEmail(recipientEmail));
        } catch (Exception ex) {
            log.warn("Checkout {} notification email failed. recipient={}, error={}",
                    recipientType, maskEmail(recipientEmail), ex.getMessage(), ex);
        }
    }

    private boolean hasVerifiedEmail(User user) {
        return user != null
                && Boolean.TRUE.equals(user.getEmailVerified())
                && user.getEmail() != null
                && !user.getEmail().isBlank();
    }

    private String buildBuyerItemSummary(List<Transaction> itemTransactions) {
        StringBuilder summary = new StringBuilder();
        for (Transaction transaction : itemTransactions) {
            Item item = transaction.getItem();
            if (item == null) {
                continue;
            }
            if (!summary.isEmpty()) {
                summary.append("\n");
            }
            summary.append("- ")
                    .append(item.getTitle())
                    .append(" (")
                    .append(displayAmount(transaction.getAmount()))
                    .append(")");
        }
        return summary.isEmpty() ? "- Purchased item details unavailable" : summary.toString();
    }

    private String displayAmount(Integer amount) {
        return "NPR " + (amount == null ? 0 : amount);
    }

    private String resolveFromAddress() {
        if (appMailFrom != null && !appMailFrom.isBlank()) {
            return appMailFrom.trim();
        }
        return mailUsername == null ? "" : mailUsername.trim();
    }

    private String firstNonBlank(String primary, String fallback) {
        if (primary != null && !primary.isBlank()) {
            return primary.trim();
        }
        return fallback == null ? "" : fallback.trim();
    }

    private String maskEmail(String email) {
        if (email == null || email.isBlank() || !email.contains("@")) {
            return "***";
        }
        String[] parts = email.trim().split("@", 2);
        String local = parts[0];
        String domain = parts[1];
        String visibleLocal = local.length() <= 2 ? local.substring(0, 1) : local.substring(0, 2);
        return visibleLocal + "***@" + domain;
    }
}
