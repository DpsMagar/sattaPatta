package com.sattaPatta.Services.admin;

import com.sattaPatta.DTO.Admin.AdminDonationReportResponse;
import com.sattaPatta.DTO.Admin.AdminDonationResponse;
import com.sattaPatta.DTO.Admin.AdminDonationUpdateRequest;
import com.sattaPatta.Models.Donation;
import com.sattaPatta.Models.TokenTransaction;
import com.sattaPatta.Models.TokenWallet;
import com.sattaPatta.Models.User;
import com.sattaPatta.Repositories.DonationRepository;
import com.sattaPatta.Repositories.TokenTransactionRepository;
import com.sattaPatta.Repositories.TokenWalletRepository;
import com.sattaPatta.Services.ImageStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AdminDonationService {

    private static final Set<String> ALLOWED_STATUSES = Set.of(
            "REQUESTED",
            "PICKUP_PENDING",
            "DONATION_PENDING",
            "COMPLETED",
            "REJECTED"
    );
    private static final Set<String> ALLOWED_ACTIONS = Set.of(
            "APPROVE",
            "REJECT",
            "MARK_PICKED_UP",
            "MARK_DONATED"
    );

    private final DonationRepository donationRepository;
    private final TokenWalletRepository tokenWalletRepository;
    private final TokenTransactionRepository tokenTransactionRepository;
    private final ImageStorageService imageStorageService;
    private final AdminActionMailService adminActionMailService;

    public List<AdminDonationResponse> listDonations(String status) {
        String normalizedStatus = normalizeStatus(status);
        return donationRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(donation -> normalizedStatus == null || normalizedStatus.equals(resolveStatus(donation.getStatus())))
                .map(this::toResponse)
                .toList();
    }

    public AdminDonationReportResponse buildReport() {
        List<AdminDonationResponse> donations = donationRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .toList();

        return AdminDonationReportResponse.builder()
                .totalRequests(donations.size())
                .requested(countStatus(donations, "REQUESTED"))
                .pickupPending(countStatus(donations, "PICKUP_PENDING"))
                .donationPending(countStatus(donations, "DONATION_PENDING"))
                .completed(countStatus(donations, "COMPLETED"))
                .rejected(countStatus(donations, "REJECTED"))
                .totalItems(donations.stream().mapToLong(donation -> donation.getItemCount() == null ? 0 : donation.getItemCount()).sum())
                .washingNeeded(donations.stream().filter(donation -> Boolean.TRUE.equals(donation.getNeedsWashing())).count())
                .estimatedRewards(donations.stream().mapToLong(donation -> donation.getReward() == null ? 0 : donation.getReward()).sum())
                .recentDonations(donations.stream().limit(8).toList())
                .build();
    }

    @Transactional
    public AdminDonationResponse updateDonation(Long id, AdminDonationUpdateRequest request) {
        Donation donation = donationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Donation request not found"));
        boolean wasCompleted = isCompleted(donation);
        String previousStatus = resolveStatus(donation.getStatus());
        List<String> changedFields = new ArrayList<>();

        if (request.getReward() != null) {
            addChange(changedFields, "reward", donation.getReward(), request.getReward());
            donation.setReward(request.getReward());
        }
        if (request.getAdminNotes() != null) {
            String nextValue = trimToNull(request.getAdminNotes());
            addChange(changedFields, "admin notes", donation.getAdminNotes(), nextValue);
            donation.setAdminNotes(nextValue);
        }
        if (request.getContactName() != null) {
            String nextValue = trimToNull(request.getContactName());
            addChange(changedFields, "contact name", donation.getContactName(), nextValue);
            donation.setContactName(nextValue);
        }
        if (request.getContactPhone() != null) {
            String nextValue = trimToNull(request.getContactPhone());
            addChange(changedFields, "contact phone", donation.getContactPhone(), nextValue);
            donation.setContactPhone(nextValue);
        }
        if (request.getPickupAddress() != null) {
            String nextValue = trimToNull(request.getPickupAddress());
            addChange(changedFields, "pickup address", donation.getPickupAddress(), nextValue);
            donation.setPickupAddress(nextValue);
        }
        if (request.getPickupCity() != null) {
            String nextValue = trimToNull(request.getPickupCity());
            addChange(changedFields, "pickup city", donation.getPickupCity(), nextValue);
            donation.setPickupCity(nextValue);
        }
        if (request.getPickupArea() != null) {
            String nextValue = trimToNull(request.getPickupArea());
            addChange(changedFields, "pickup area", donation.getPickupArea(), nextValue);
            donation.setPickupArea(nextValue);
        }
        if (request.getPickupLandmark() != null) {
            String nextValue = trimToNull(request.getPickupLandmark());
            addChange(changedFields, "pickup landmark", donation.getPickupLandmark(), nextValue);
            donation.setPickupLandmark(nextValue);
        }
        if (request.getPreferredPickupDate() != null) {
            addChange(changedFields, "preferred pickup date", donation.getPreferredPickupDate(), request.getPreferredPickupDate());
            donation.setPreferredPickupDate(request.getPreferredPickupDate());
        }
        if (request.getPreferredPickupWindow() != null) {
            String nextValue = trimToNull(request.getPreferredPickupWindow());
            addChange(changedFields, "preferred pickup time", donation.getPreferredPickupWindow(), nextValue);
            donation.setPreferredPickupWindow(nextValue);
        }

        String status = normalizeStatus(request.getStatus());
        if (status != null) {
            transitionStatus(donation, status);
        }

        creditRewardIfCompleted(donation, wasCompleted);
        Donation saved = donationRepository.save(donation);
        if (!previousStatus.equals(resolveStatus(saved.getStatus()))) {
            adminActionMailService.notifyDonationStatus(saved);
        }
        if (!changedFields.isEmpty()) {
            adminActionMailService.notifyDonationDetailsUpdated(saved, String.join(", ", changedFields));
        }
        return toResponse(saved);
    }

    @Transactional
    public AdminDonationResponse applyAction(Long id, String action) {
        Donation donation = donationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Donation request not found"));
        boolean wasCompleted = isCompleted(donation);

        switch (normalizeAction(action)) {
            case "APPROVE" -> transitionStatus(donation, "PICKUP_PENDING");
            case "REJECT" -> transitionStatus(donation, "REJECTED");
            case "MARK_PICKED_UP" -> transitionStatus(donation, "DONATION_PENDING");
            case "MARK_DONATED" -> transitionStatus(donation, "COMPLETED");
            default -> throw new IllegalArgumentException("Unsupported donation action");
        }

        creditRewardIfCompleted(donation, wasCompleted);
        Donation saved = donationRepository.save(donation);
        adminActionMailService.notifyDonationStatus(saved);
        return toResponse(saved);
    }

    private long countStatus(List<AdminDonationResponse> donations, String status) {
        return donations.stream().filter(donation -> status.equals(donation.getStatus())).count();
    }

    private AdminDonationResponse toResponse(Donation donation) {
        User user = donation.getUser();
        return AdminDonationResponse.builder()
                .id(donation.getId())
                .donorName(user != null ? user.getUsername() : "Unknown")
                .donorPhone(user != null ? user.getPhone() : null)
                .itemCount(donation.getItemCount())
                .itemDescription(donation.getItemDescription())
                .needsWashing(donation.getNeedsWashing())
                .hasShoesOrAccessories(donation.getHasShoesOrAccessories())
                .collectionImage(imageStorageService.resolveImageUrl(donation.getCollectionImage(), null))
                .contactName(donation.getContactName())
                .contactPhone(donation.getContactPhone())
                .pickupAddress(donation.getPickupAddress())
                .pickupCity(donation.getPickupCity())
                .pickupArea(donation.getPickupArea())
                .pickupLandmark(donation.getPickupLandmark())
                .preferredPickupDate(donation.getPreferredPickupDate())
                .preferredPickupWindow(donation.getPreferredPickupWindow())
                .donationNotes(donation.getDonationNotes())
                .adminNotes(donation.getAdminNotes())
                .status(resolveStatus(donation.getStatus()))
                .reward(donation.getReward())
                .requestedAt(donation.getCreatedAt())
                .updatedAt(donation.getUpdatedAt())
                .build();
    }

    private String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        String normalized = resolveStatus(status);
        if (!ALLOWED_STATUSES.contains(normalized)) {
            throw new IllegalArgumentException("Unsupported donation status");
        }
        return normalized;
    }

    private String normalizeAction(String action) {
        if (action == null || action.isBlank()) {
            throw new IllegalArgumentException("Donation action is required");
        }
        String normalized = action.trim().toUpperCase(Locale.ROOT);
        if (!ALLOWED_ACTIONS.contains(normalized)) {
            throw new IllegalArgumentException("Unsupported donation action");
        }
        return normalized;
    }

    private String resolveStatus(String status) {
        if (status == null || status.isBlank() || "PENDING".equalsIgnoreCase(status)) {
            return "REQUESTED";
        }
        return status.trim().toUpperCase(Locale.ROOT);
    }

    private boolean isCompleted(Donation donation) {
        return "COMPLETED".equals(resolveStatus(donation.getStatus()));
    }

    private void transitionStatus(Donation donation, String targetStatus) {
        String currentStatus = resolveStatus(donation.getStatus());
        if (currentStatus.equals(targetStatus)) {
            return;
        }

        boolean allowed = switch (currentStatus) {
            case "REQUESTED" -> "PICKUP_PENDING".equals(targetStatus) || "REJECTED".equals(targetStatus);
            case "PICKUP_PENDING" -> "DONATION_PENDING".equals(targetStatus);
            case "DONATION_PENDING" -> "COMPLETED".equals(targetStatus);
            default -> false;
        };

        if (!allowed) {
            throw new IllegalArgumentException("Invalid donation status transition from " + currentStatus + " to " + targetStatus);
        }

        donation.setStatus(targetStatus);
    }

    private void creditRewardIfCompleted(Donation donation, boolean wasCompleted) {
        if (wasCompleted || !isCompleted(donation)) {
            return;
        }

        User user = donation.getUser();
        if (user == null) {
            return;
        }

        int reward = donation.getReward() == null ? 0 : donation.getReward();
        if (reward <= 0) {
            return;
        }

        TokenWallet wallet = tokenWalletRepository.findByUser(user)
                .orElse(TokenWallet.builder()
                        .user(user)
                        .balance(0)
                        .build());
        wallet.setBalance(wallet.getBalance() + reward);
        tokenWalletRepository.save(wallet);

        tokenTransactionRepository.save(TokenTransaction.builder()
                .user(user)
                .tokensChanged(reward)
                .reason("DONATION_REWARD")
                .build());
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private void addChange(List<String> changedFields, String label, Object previousValue, Object nextValue) {
        if (!Objects.equals(previousValue, nextValue)) {
            changedFields.add(label);
        }
    }
}
