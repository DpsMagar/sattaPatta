package com.sattaPatta.Services.admin;

import com.sattaPatta.Enums.OrderAction;
import com.sattaPatta.Enums.ProductAction;
import com.sattaPatta.Enums.UserStatusAction;
import com.sattaPatta.Models.Donation;
import com.sattaPatta.Models.Item;
import com.sattaPatta.Models.Recycling;
import com.sattaPatta.Models.Transaction;
import com.sattaPatta.Models.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminActionMailService {

    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Value("${app.mail.from:}")
    private String appMailFrom;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    public void notifyOrderAction(Transaction transaction, OrderAction action) {
        if (transaction == null || action == null) {
            return;
        }

        scheduleAfterCommit(() -> {
            Item item = transaction.getItem();
            User buyer = transaction.getBuyer();
            User seller = item != null ? item.getUser() : null;

            switch (action) {
                case COMPLETE -> {
                    sendBuyerOrderMail(buyer, "Your SattaPatta order has been confirmed", """
                            Hi %s,

                            Your order %s for "%s" has been confirmed by our team.

                            Amount: %s
                            Admin note: %s

                            We will coordinate the next steps for delivery or handover shortly.

                            Regards,
                            SattaPatta Team
                            """.formatted(
                            displayName(buyer, transaction.getCustomerName()),
                            orderNumber(transaction),
                            itemTitle(item),
                            displayAmount(transaction.getAmount()),
                            firstNonBlank(transaction.getAdminNotes(), "Order confirmed.")
                    ), "buyer order confirmation");
                    sendSellerOrderMail(seller, "Your SattaPatta item sale has been confirmed", """
                            Hi %s,

                            The sale for "%s" has been confirmed.

                            Order: %s
                            Amount: %s

                            Please keep the item ready while our team coordinates the handover.

                            Regards,
                            SattaPatta Team
                            """.formatted(
                            displayName(seller, "Seller"),
                            itemTitle(item),
                            orderNumber(transaction),
                            displayAmount(transaction.getAmount())
                    ), "seller order confirmation");
                }
                case REFUND -> {
                    sendBuyerOrderMail(buyer, "Your SattaPatta order has been cancelled", """
                            Hi %s,

                            Your order %s for "%s" has been cancelled by our team.

                            Amount: %s
                            Admin note: %s

                            If a refund applies, it will be handled according to the payment and refund policy.

                            Regards,
                            SattaPatta Team
                            """.formatted(
                            displayName(buyer, transaction.getCustomerName()),
                            orderNumber(transaction),
                            itemTitle(item),
                            displayAmount(transaction.getAmount()),
                            firstNonBlank(transaction.getAdminNotes(), "Order cancelled by admin.")
                    ), "buyer order cancellation");
                    sendSellerOrderMail(seller, "A SattaPatta sale was cancelled", """
                            Hi %s,

                            The order for "%s" has been cancelled, and the item has been returned to available status.

                            Order: %s

                            Regards,
                            SattaPatta Team
                            """.formatted(
                            displayName(seller, "Seller"),
                            itemTitle(item),
                            orderNumber(transaction)
                    ), "seller order cancellation");
                }
                case APPROVE_CANCELLATION -> {
                    sendBuyerOrderMail(buyer, "Your cancellation request has been approved", """
                            Hi %s,

                            Your cancellation request for order %s has been approved.

                            Item: %s
                            Refund amount: %s
                            Admin note: %s

                            Your refund is now waiting for payout processing.

                            Regards,
                            SattaPatta Team
                            """.formatted(
                            displayName(buyer, transaction.getCustomerName()),
                            orderNumber(transaction),
                            itemTitle(item),
                            displayAmount(calculateRefundAmount(transaction.getAmount())),
                            firstNonBlank(transaction.getAdminNotes(), "Cancellation request approved.")
                    ), "buyer cancellation approval");
                    sendSellerOrderMail(seller, "A cancellation request was approved", """
                            Hi %s,

                            The buyer cancellation request for "%s" has been approved.

                            Order: %s

                            The item has been returned to available status.

                            Regards,
                            SattaPatta Team
                            """.formatted(
                            displayName(seller, "Seller"),
                            itemTitle(item),
                            orderNumber(transaction)
                    ), "seller cancellation approval");
                }
                case REJECT_CANCELLATION -> sendBuyerOrderMail(buyer, "Your cancellation request was not approved", """
                        Hi %s,

                        Your cancellation request for order %s was reviewed and not approved.

                        Item: %s
                        Admin note: %s

                        The order remains active. Please contact support if you need further help.

                        Regards,
                        SattaPatta Team
                        """.formatted(
                        displayName(buyer, transaction.getCustomerName()),
                        orderNumber(transaction),
                        itemTitle(item),
                        firstNonBlank(transaction.getAdminNotes(), "Cancellation request rejected.")
                ), "buyer cancellation rejection");
                case PROCESS_REFUND -> sendBuyerOrderMail(buyer, "Your SattaPatta refund has been processed", """
                        Hi %s,

                        Your refund for order %s has been marked as processed.

                        Item: %s
                        Refund amount: %s
                        Admin note: %s

                        Please allow normal payment-provider processing time for the amount to reflect.

                        Regards,
                        SattaPatta Team
                        """.formatted(
                        displayName(buyer, transaction.getCustomerName()),
                        orderNumber(transaction),
                        itemTitle(item),
                        displayAmount(calculateRefundAmount(transaction.getAmount())),
                        firstNonBlank(transaction.getAdminNotes(), "Refund processed by admin.")
                ), "buyer refund processed");
                default -> {
                }
            }
        });
    }

    public void notifyProductModeration(Item item, ProductAction action, String notes) {
        if (item == null || action == null) {
            return;
        }

        scheduleAfterCommit(() -> {
            User owner = item.getUser();
            if (ProductAction.APPROVE.equals(action)) {
                sendUserMail(owner, "Your SattaPatta listing is approved", """
                        Hi %s,

                        Your listing "%s" has been approved and is now visible on SattaPatta.

                        %s
                        Review note: %s

                        Thank you for listing with SattaPatta.

                        Regards,
                        SattaPatta Team
                        """.formatted(
                        displayName(owner, "User"),
                        itemTitle(item),
                        listingChargeSummary(item),
                        firstNonBlank(notes, "Approved for storefront")
                ), "listing approval");
            } else if (ProductAction.REJECT.equals(action)) {
                sendUserMail(owner, "Your SattaPatta listing was not approved", """
                        Hi %s,

                        Your listing "%s" was reviewed and not approved for the storefront.

                        Reason: %s

                        You may update the listing details and submit again if appropriate.

                        Regards,
                        SattaPatta Team
                        """.formatted(
                        displayName(owner, "User"),
                        itemTitle(item),
                        firstNonBlank(notes, "The listing did not meet the current review requirements.")
                ), "listing rejection");
            }
        });
    }

    public void notifyDonationStatus(Donation donation) {
        if (donation == null) {
            return;
        }

        scheduleAfterCommit(() -> {
            User user = donation.getUser();
            String status = resolveStatus(donation.getStatus(), "REQUESTED");
            switch (status) {
                case "PICKUP_PENDING" -> sendUserMail(user, "Your donation pickup request has been approved", """
                        Hi %s,

                        Your donation request has been approved and is now waiting for pickup.

                        Pickup address: %s
                        Preferred pickup: %s
                        Admin note: %s

                        Our team will coordinate collection with you.

                        Regards,
                        SattaPatta Team
                        """.formatted(
                        displayName(user, donation.getContactName()),
                        donationAddress(donation),
                        donationPickupWindow(donation),
                        firstNonBlank(donation.getAdminNotes(), "Pickup request approved.")
                ), "donation approval");
                case "REJECTED" -> sendUserMail(user, "Your donation request was not approved", """
                        Hi %s,

                        Your donation request was reviewed and not approved at this time.

                        Admin note: %s

                        Thank you for considering SattaPatta for your donation.

                        Regards,
                        SattaPatta Team
                        """.formatted(
                        displayName(user, donation.getContactName()),
                        firstNonBlank(donation.getAdminNotes(), "Donation request rejected.")
                ), "donation rejection");
                case "DONATION_PENDING" -> sendUserMail(user, "Your donation items have been picked up", """
                        Hi %s,

                        Your donation items have been collected and are now being processed by our team.

                        Request: Donation #%s
                        Admin note: %s

                        We will update you when the donation is completed.

                        Regards,
                        SattaPatta Team
                        """.formatted(
                        displayName(user, donation.getContactName()),
                        donation.getId(),
                        firstNonBlank(donation.getAdminNotes(), "Donation picked up.")
                ), "donation picked up");
                case "COMPLETED" -> sendUserMail(user, "Your donation has been completed", """
                        Hi %s,

                        Your donation has been completed. Thank you for contributing through SattaPatta.

                        Reward credited: %s tokens
                        Admin note: %s

                        Regards,
                        SattaPatta Team
                        """.formatted(
                        displayName(user, donation.getContactName()),
                        donation.getReward() == null ? 0 : donation.getReward(),
                        firstNonBlank(donation.getAdminNotes(), "Donation completed.")
                ), "donation completion");
                default -> {
                }
            }
        });
    }

    public void notifyDonationDetailsUpdated(Donation donation, String changedFields) {
        if (donation == null || changedFields == null || changedFields.isBlank()) {
            return;
        }

        scheduleAfterCommit(() -> sendUserMail(donation.getUser(), "Your donation request details were updated", """
                Hi %s,

                We updated details for your donation request.

                Updated fields: %s
                Pickup address: %s
                Preferred pickup: %s
                Reward: %s tokens
                Admin note: %s

                Regards,
                SattaPatta Team
                """.formatted(
                displayName(donation.getUser(), donation.getContactName()),
                changedFields,
                donationAddress(donation),
                donationPickupWindow(donation),
                donation.getReward() == null ? 0 : donation.getReward(),
                firstNonBlank(donation.getAdminNotes(), "Donation request updated.")
        ), "donation detail update"));
    }

    public void notifyRecyclingStatus(Recycling recycling) {
        if (recycling == null) {
            return;
        }

        scheduleAfterCommit(() -> {
            User user = recycling.getUser();
            String status = resolveStatus(recycling.getStatus(), "REQUESTED");
            switch (status) {
                case "PICKUP_PENDING" -> sendUserMail(user, "Your recycle pickup request has been approved", """
                        Hi %s,

                        Your recycle request for "%s" has been approved and is waiting for pickup.

                        Admin note: %s

                        Our team will coordinate collection with you.

                        Regards,
                        SattaPatta Team
                        """.formatted(
                        displayName(user, "User"),
                        recycleTitle(recycling),
                        firstNonBlank(recycling.getAdminNotes(), "Recycle pickup approved.")
                ), "recycle approval");
                case "REJECTED" -> sendUserMail(user, "Your recycle request was not approved", """
                        Hi %s,

                        Your recycle request for "%s" was reviewed and not approved at this time.

                        Admin note: %s

                        Regards,
                        SattaPatta Team
                        """.formatted(
                        displayName(user, "User"),
                        recycleTitle(recycling),
                        firstNonBlank(recycling.getAdminNotes(), "Recycle request rejected.")
                ), "recycle rejection");
                case "RECYCLING_PENDING" -> sendUserMail(user, "Your recycle item has been picked up", """
                        Hi %s,

                        Your recycle item "%s" has been collected and is now being processed.

                        Admin note: %s

                        We will update you when recycling is completed.

                        Regards,
                        SattaPatta Team
                        """.formatted(
                        displayName(user, "User"),
                        recycleTitle(recycling),
                        firstNonBlank(recycling.getAdminNotes(), "Recycle item picked up.")
                ), "recycle picked up");
                case "COMPLETED" -> sendUserMail(user, "Your recycling has been completed", """
                        Hi %s,

                        Your recycling request for "%s" has been completed.

                        Credits awarded: %s tokens
                        Admin note: %s

                        Thank you for recycling with SattaPatta.

                        Regards,
                        SattaPatta Team
                        """.formatted(
                        displayName(user, "User"),
                        recycleTitle(recycling),
                        recycling.getCreditsAwarded(),
                        firstNonBlank(recycling.getAdminNotes(), "Recycling completed.")
                ), "recycle completion");
                default -> {
                }
            }
        });
    }

    public void notifyRecyclingDetailsUpdated(Recycling recycling, String changedFields) {
        if (recycling == null || changedFields == null || changedFields.isBlank()) {
            return;
        }

        scheduleAfterCommit(() -> sendUserMail(recycling.getUser(), "Your recycle request details were updated", """
                Hi %s,

                We updated details for your recycle request "%s".

                Updated fields: %s
                Item count: %s
                Approximate weight: %s kg
                Credits: %s tokens
                Admin note: %s

                Regards,
                SattaPatta Team
                """.formatted(
                displayName(recycling.getUser(), "User"),
                recycleTitle(recycling),
                changedFields,
                recycling.getItemCount() == null ? "-" : recycling.getItemCount(),
                recycling.getApproximateWeightKg() == null ? "-" : recycling.getApproximateWeightKg(),
                recycling.getCreditsAwarded(),
                firstNonBlank(recycling.getAdminNotes(), "Recycle request updated.")
        ), "recycle detail update"));
    }

    public void notifyUserStatus(User user, UserStatusAction action) {
        if (user == null || action == null) {
            return;
        }

        scheduleAfterCommit(() -> {
            switch (action) {
                case ACTIVATE -> sendUserMail(user, "Your SattaPatta account is active", """
                        Hi %s,

                        Your SattaPatta account has been activated. You can now sign in and continue using your account.

                        Regards,
                        SattaPatta Team
                        """.formatted(displayName(user, "User")), "account activation");
                case SUSPEND -> sendUserMail(user, "Your SattaPatta account has been suspended", """
                        Hi %s,

                        Your SattaPatta account has been suspended by our team.

                        During suspension, access to account features may be limited. Please contact support if you believe this needs review.

                        Regards,
                        SattaPatta Team
                        """.formatted(displayName(user, "User")), "account suspension");
                case BAN -> sendUserMail(user, "Your SattaPatta account has been banned", """
                        Hi %s,

                        Your SattaPatta account has been banned following an administrative review.

                        Please contact support if you need clarification.

                        Regards,
                        SattaPatta Team
                        """.formatted(displayName(user, "User")), "account ban");
                default -> {
                }
            }
        });
    }

    private void sendBuyerOrderMail(User buyer, String subject, String body, String context) {
        sendUserMail(buyer, subject, body, context);
    }

    private void sendSellerOrderMail(User seller, String subject, String body, String context) {
        sendUserMail(seller, subject, body, context);
    }

    private void sendUserMail(User user, String subject, String body, String context) {
        if (!hasVerifiedEmail(user)) {
            log.info("Admin action email skipped because user email is not verified or unavailable. context={}, userId={}",
                    context, user != null ? user.getId() : null);
            return;
        }

        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        String fromAddress = resolveFromAddress();
        if (mailSender == null || fromAddress.isBlank()) {
            log.warn("Admin action email skipped because mail is not configured. context={}, mailSenderConfigured={}, fromConfigured={}",
                    context, mailSender != null, !fromAddress.isBlank());
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(user.getEmail().trim());
        message.setSubject(subject);
        message.setText(body);

        try {
            mailSender.send(message);
            log.info("Admin action email sent. context={}, recipient={}", context, maskEmail(user.getEmail()));
        } catch (Exception ex) {
            log.warn("Admin action email failed. context={}, recipient={}, error={}",
                    context, maskEmail(user.getEmail()), ex.getMessage(), ex);
        }
    }

    private void scheduleAfterCommit(Runnable task) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    task.run();
                }
            });
            return;
        }
        task.run();
    }

    private boolean hasVerifiedEmail(User user) {
        return user != null
                && Boolean.TRUE.equals(user.getEmailVerified())
                && user.getEmail() != null
                && !user.getEmail().isBlank();
    }

    private String resolveFromAddress() {
        if (appMailFrom != null && !appMailFrom.isBlank()) {
            return appMailFrom.trim();
        }
        return mailUsername == null ? "" : mailUsername.trim();
    }

    private String displayName(User user, String fallback) {
        if (fallback != null && !fallback.isBlank()) {
            return fallback.trim();
        }
        return user != null && user.getUsername() != null && !user.getUsername().isBlank()
                ? user.getUsername().trim()
                : "User";
    }

    private String orderNumber(Transaction transaction) {
        return transaction != null && transaction.getId() != null ? "ORD-" + transaction.getId() : "your order";
    }

    private String itemTitle(Item item) {
        return item != null && item.getTitle() != null && !item.getTitle().isBlank()
                ? item.getTitle().trim()
                : "your item";
    }

    private String recycleTitle(Recycling recycling) {
        return recycling != null && recycling.getItem() != null
                ? itemTitle(recycling.getItem())
                : "your recycle item";
    }

    private String displayAmount(Integer amount) {
        return "NPR " + (amount == null ? 0 : amount);
    }

    private int calculateRefundAmount(Integer amount) {
        if (amount == null || amount <= 0) {
            return 0;
        }
        return (int) Math.floor(amount * 0.9d);
    }

    private String listingChargeSummary(Item item) {
        int freeListings = item.getFreeListingsUsed() == null ? 0 : item.getFreeListingsUsed();
        int walletTokens = item.getWalletTokensUsed() == null ? 0 : item.getWalletTokensUsed();
        int promoTokens = item.getPromoTokensUsed() == null ? 0 : item.getPromoTokensUsed();
        if (freeListings > 0) {
            return "A free-listing promo was applied to this listing.";
        }
        if (walletTokens > 0 || promoTokens > 0) {
            return "Listing charge applied: " + walletTokens + " wallet token(s) and " + promoTokens + " promo token(s).";
        }
        return "No listing token charge was applied.";
    }

    private String donationAddress(Donation donation) {
        return firstNonBlank(joinNonBlank(donation.getPickupAddress(), donation.getPickupArea(), donation.getPickupCity()), "Pickup address unavailable");
    }

    private String donationPickupWindow(Donation donation) {
        String date = donation.getPreferredPickupDate() == null ? "" : donation.getPreferredPickupDate().toString();
        return firstNonBlank(joinNonBlank(date, donation.getPreferredPickupWindow()), "Preferred pickup time unavailable");
    }

    private String resolveStatus(String status, String fallback) {
        return status == null || status.isBlank() ? fallback : status.trim().toUpperCase();
    }

    private String joinNonBlank(String... values) {
        StringBuilder builder = new StringBuilder();
        for (String value : values) {
            if (value == null || value.isBlank()) {
                continue;
            }
            if (!builder.isEmpty()) {
                builder.append(", ");
            }
            builder.append(value.trim());
        }
        return builder.toString();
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
