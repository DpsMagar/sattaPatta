package com.sattaPatta.Services.admin;

import com.sattaPatta.DTO.Admin.AdminRecycleReportResponse;
import com.sattaPatta.DTO.Admin.AdminRecycleResponse;
import com.sattaPatta.DTO.Admin.AdminRecycleUpdateRequest;
import com.sattaPatta.Enums.ItemStatus;
import com.sattaPatta.Models.Item;
import com.sattaPatta.Models.Recycling;
import com.sattaPatta.Models.TokenTransaction;
import com.sattaPatta.Models.TokenWallet;
import com.sattaPatta.Models.User;
import com.sattaPatta.Repositories.ItemRepository;
import com.sattaPatta.Repositories.RecyclingRepository;
import com.sattaPatta.Repositories.TokenTransactionRepository;
import com.sattaPatta.Repositories.TokenWalletRepository;
import com.sattaPatta.Services.ImageStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AdminRecycleService {

    private static final Set<String> ALLOWED_STATUSES = Set.of(
            "REQUESTED",
            "PICKUP_PENDING",
            "RECYCLING_PENDING",
            "COMPLETED",
            "REJECTED",
            "CANCELLED"
    );
    private static final Set<String> ALLOWED_ACTIONS = Set.of(
            "APPROVE",
            "REJECT",
            "MARK_PICKED_UP",
            "MARK_RECYCLED"
    );

    private final RecyclingRepository recyclingRepository;
    private final ItemRepository itemRepository;
    private final TokenWalletRepository tokenWalletRepository;
    private final TokenTransactionRepository tokenTransactionRepository;
    private final ImageStorageService imageStorageService;
    private final AdminActionMailService adminActionMailService;

    public List<AdminRecycleResponse> listRecycling(String status) {
        String normalizedStatus = normalizeStatus(status);
        return recyclingRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(recycling -> normalizedStatus == null || normalizedStatus.equals(resolveStatus(recycling.getStatus())))
                .map(this::toResponse)
                .toList();
    }

    public AdminRecycleReportResponse buildReport() {
        List<AdminRecycleResponse> rows = recyclingRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .toList();

        return AdminRecycleReportResponse.builder()
                .totalRequests(rows.size())
                .requested(countStatus(rows, "REQUESTED"))
                .pickupPending(countStatus(rows, "PICKUP_PENDING"))
                .recyclingPending(countStatus(rows, "RECYCLING_PENDING"))
                .completed(countStatus(rows, "COMPLETED"))
                .rejected(countStatus(rows, "REJECTED"))
                .totalItems(rows.stream().mapToLong(row -> row.getItemCount() == null ? 0 : row.getItemCount()).sum())
                .totalWeightKg(rows.stream()
                        .map(AdminRecycleResponse::getApproximateWeightKg)
                        .filter(value -> value != null)
                        .reduce(BigDecimal.ZERO, BigDecimal::add))
                .estimatedCredits(rows.stream().mapToLong(row -> row.getCreditsAwarded() == null ? 0 : row.getCreditsAwarded()).sum())
                .recentRecycling(rows.stream().limit(8).toList())
                .build();
    }

    @Transactional
    public AdminRecycleResponse updateRecycling(Long id, AdminRecycleUpdateRequest request) {
        Recycling recycling = recyclingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Recycle request not found"));
        boolean wasCompleted = isCompleted(recycling);
        String previousStatus = resolveStatus(recycling.getStatus());
        List<String> changedFields = new ArrayList<>();

        if (request.getCreditsAwarded() != null) {
            addChange(changedFields, "credits", recycling.getCreditsAwarded(), request.getCreditsAwarded());
            recycling.setCreditsAwarded(request.getCreditsAwarded());
        }
        if (request.getItemCount() != null) {
            addChange(changedFields, "item count", recycling.getItemCount(), request.getItemCount());
            recycling.setItemCount(request.getItemCount());
        }
        if (request.getApproximateWeightKg() != null) {
            addChange(changedFields, "approximate weight", recycling.getApproximateWeightKg(), request.getApproximateWeightKg());
            recycling.setApproximateWeightKg(request.getApproximateWeightKg());
        }
        if (request.getItemCondition() != null) {
            String nextValue = trimToNull(request.getItemCondition());
            addChange(changedFields, "condition", recycling.getItemCondition(), nextValue);
            recycling.setItemCondition(nextValue);
        }
        if (request.getNotes() != null) {
            String nextValue = trimToNull(request.getNotes());
            addChange(changedFields, "user notes", recycling.getNotes(), nextValue);
            recycling.setNotes(nextValue);
        }
        if (request.getAdminNotes() != null) {
            String nextValue = trimToNull(request.getAdminNotes());
            addChange(changedFields, "admin notes", recycling.getAdminNotes(), nextValue);
            recycling.setAdminNotes(nextValue);
        }

        String status = normalizeStatus(request.getStatus());
        if (status != null) {
            transitionStatus(recycling, status);
        }

        syncItemStatus(recycling);
        creditRewardIfCompleted(recycling, wasCompleted);
        Recycling saved = recyclingRepository.save(recycling);
        if (!previousStatus.equals(resolveStatus(saved.getStatus()))) {
            adminActionMailService.notifyRecyclingStatus(saved);
        }
        if (!changedFields.isEmpty()) {
            adminActionMailService.notifyRecyclingDetailsUpdated(saved, String.join(", ", changedFields));
        }
        return toResponse(saved);
    }

    @Transactional
    public AdminRecycleResponse applyAction(Long id, String action) {
        Recycling recycling = recyclingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Recycle request not found"));
        boolean wasCompleted = isCompleted(recycling);

        switch (normalizeAction(action)) {
            case "APPROVE" -> transitionStatus(recycling, "PICKUP_PENDING");
            case "REJECT" -> transitionStatus(recycling, "REJECTED");
            case "MARK_PICKED_UP" -> transitionStatus(recycling, "RECYCLING_PENDING");
            case "MARK_RECYCLED" -> transitionStatus(recycling, "COMPLETED");
            default -> throw new IllegalArgumentException("Unsupported recycle action");
        }

        syncItemStatus(recycling);
        creditRewardIfCompleted(recycling, wasCompleted);
        Recycling saved = recyclingRepository.save(recycling);
        adminActionMailService.notifyRecyclingStatus(saved);
        return toResponse(saved);
    }

    private long countStatus(List<AdminRecycleResponse> rows, String status) {
        return rows.stream().filter(row -> status.equals(row.getStatus())).count();
    }

    private AdminRecycleResponse toResponse(Recycling recycling) {
        User user = recycling.getUser();
        Item item = recycling.getItem();
        return AdminRecycleResponse.builder()
                .id(recycling.getId())
                .itemId(item != null ? item.getId() : null)
                .recyclerName(user != null ? user.getUsername() : "Unknown")
                .recyclerPhone(user != null ? user.getPhone() : null)
                .title(item != null ? item.getTitle() : "Recycle request")
                .description(item != null ? item.getDescription() : null)
                .primaryImage(item != null ? imageStorageService.resolveProductImageUrl(item.getPrimaryImage(), null) : null)
                .secondaryImage(item != null ? imageStorageService.resolveProductImageUrl(item.getSecondaryImage(), null) : null)
                .itemCount(recycling.getItemCount())
                .approximateWeightKg(recycling.getApproximateWeightKg())
                .itemCondition(recycling.getItemCondition())
                .notes(recycling.getNotes())
                .adminNotes(recycling.getAdminNotes())
                .status(resolveStatus(recycling.getStatus()))
                .creditsAwarded(recycling.getCreditsAwarded())
                .requestedAt(recycling.getCreatedAt())
                .updatedAt(recycling.getUpdatedAt())
                .build();
    }

    private String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        String normalized = resolveStatus(status);
        if (!ALLOWED_STATUSES.contains(normalized)) {
            throw new IllegalArgumentException("Unsupported recycle status");
        }
        return normalized;
    }

    private String normalizeAction(String action) {
        if (action == null || action.isBlank()) {
            throw new IllegalArgumentException("Recycle action is required");
        }
        String normalized = action.trim().toUpperCase(Locale.ROOT);
        if (!ALLOWED_ACTIONS.contains(normalized)) {
            throw new IllegalArgumentException("Unsupported recycle action");
        }
        return normalized;
    }

    private String resolveStatus(String status) {
        if (status == null || status.isBlank() || "PENDING".equalsIgnoreCase(status)) {
            return "REQUESTED";
        }
        if ("APPROVED".equalsIgnoreCase(status)) {
            return "PICKUP_PENDING";
        }
        return status.trim().toUpperCase(Locale.ROOT);
    }

    private boolean isCompleted(Recycling recycling) {
        return "COMPLETED".equals(resolveStatus(recycling.getStatus()));
    }

    private void transitionStatus(Recycling recycling, String targetStatus) {
        String currentStatus = resolveStatus(recycling.getStatus());
        if (currentStatus.equals(targetStatus)) {
            return;
        }

        boolean allowed = switch (currentStatus) {
            case "REQUESTED" -> "PICKUP_PENDING".equals(targetStatus) || "REJECTED".equals(targetStatus);
            case "PICKUP_PENDING" -> "RECYCLING_PENDING".equals(targetStatus);
            case "RECYCLING_PENDING" -> "COMPLETED".equals(targetStatus);
            default -> false;
        };

        if (!allowed) {
            throw new IllegalArgumentException("Invalid recycle status transition from " + currentStatus + " to " + targetStatus);
        }

        recycling.setStatus(targetStatus);
    }

    private void syncItemStatus(Recycling recycling) {
        Item item = recycling.getItem();
        if (item == null) {
            return;
        }
        String status = resolveStatus(recycling.getStatus());
        if ("REJECTED".equals(status) || "CANCELLED".equals(status)) {
            item.setStatus(ItemStatus.REMOVED);
        } else {
            item.setStatus(ItemStatus.VERIFIED);
        }
        itemRepository.save(item);
    }

    private void creditRewardIfCompleted(Recycling recycling, boolean wasCompleted) {
        if (wasCompleted || !isCompleted(recycling)) {
            return;
        }

        User user = recycling.getUser();
        if (user == null) {
            return;
        }

        int credits = recycling.getCreditsAwarded();
        if (credits <= 0) {
            return;
        }

        TokenWallet wallet = tokenWalletRepository.findByUser(user)
                .orElse(TokenWallet.builder()
                        .user(user)
                        .balance(0)
                        .build());
        wallet.setBalance(wallet.getBalance() + credits);
        tokenWalletRepository.save(wallet);

        tokenTransactionRepository.save(TokenTransaction.builder()
                .user(user)
                .tokensChanged(credits)
                .reason("RECYCLING_REWARD")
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
        if (previousValue instanceof BigDecimal previousDecimal && nextValue instanceof BigDecimal nextDecimal) {
            if (previousDecimal.compareTo(nextDecimal) != 0) {
                changedFields.add(label);
            }
            return;
        }
        if (!Objects.equals(previousValue, nextValue)) {
            changedFields.add(label);
        }
    }
}
