package com.sattaPatta.Services.admin;

import com.sattaPatta.DTO.Admin.AdminOrderResponse;
import com.sattaPatta.Enums.ItemStatus;
import com.sattaPatta.Enums.OrderAction;
import com.sattaPatta.Enums.TransactionStatus;
import com.sattaPatta.Models.Item;
import com.sattaPatta.Models.Transaction;
import com.sattaPatta.Repositories.ItemRepository;
import com.sattaPatta.Repositories.TransactionRepository;
import com.sattaPatta.Services.ImageStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminOrderService {

    private final TransactionRepository transactionRepository;
    private final ItemRepository itemRepository;
    private final ImageStorageService imageStorageService;
    private final AdminActionMailService adminActionMailService;

    @Transactional(readOnly = true)
    public List<AdminOrderResponse> listOrders() {
        return transactionRepository.findAllByItemIsNotNullOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AdminOrderResponse> listCancellationRequests() {
        return transactionRepository.findAllByCancellationRequestedTrueOrderByCreatedAtDesc()
                .stream()
                .filter(transaction -> transaction.getItem() != null)
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AdminOrderResponse> listRefundProcessing() {
        return transactionRepository.findAllByCancellationApprovedTrueAndRefundProcessedFalseOrderByCreatedAtDesc()
                .stream()
                .filter(transaction -> transaction.getItem() != null)
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public AdminOrderResponse handleAction(Long id, OrderAction action, String notes) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        Item item = transaction.getItem();
        String normalizedNotes = notes == null ? null : notes.trim();

        switch (action) {
            case COMPLETE -> {
                if (normalizedNotes == null || normalizedNotes.isBlank()) {
                    throw new IllegalArgumentException("Admin notes are required");
                }
                transaction.setStatus(TransactionStatus.SUCCESS);
                transaction.setAdminNotes(normalizedNotes);
                if (item != null) {
                    item.setStatus(ItemStatus.SOLD);
                    itemRepository.save(item);
                }
            }
            case REFUND -> {
                if (normalizedNotes == null || normalizedNotes.isBlank()) {
                    throw new IllegalArgumentException("Admin notes are required");
                }
                transaction.setStatus(TransactionStatus.FAILED);
                transaction.setRefundProcessed(true);
                transaction.setAdminNotes(normalizedNotes);
                if (item != null) {
                    item.setStatus(ItemStatus.VERIFIED);
                    item.setIsDeleted(false);
                    itemRepository.save(item);
                }
            }
            case APPROVE_CANCELLATION -> {
                transaction.setCancellationRequested(false);
                transaction.setCancellationApproved(true);
                transaction.setRefundProcessed(false);
                transaction.setAdminNotes(normalizedNotes == null || normalizedNotes.isBlank()
                        ? "Cancellation request approved."
                        : normalizedNotes);
                if (item != null) {
                    item.setStatus(ItemStatus.VERIFIED);
                    item.setIsDeleted(false);
                    itemRepository.save(item);
                }
            }
            case REJECT_CANCELLATION -> {
                transaction.setStatus(TransactionStatus.SUCCESS);
                transaction.setCancellationRequested(false);
                transaction.setCancellationApproved(false);
                transaction.setRefundProcessed(false);
                transaction.setAdminNotes(normalizedNotes == null || normalizedNotes.isBlank()
                        ? "Cancellation request rejected."
                        : normalizedNotes);
                if (item != null) {
                    item.setStatus(ItemStatus.SOLD);
                    itemRepository.save(item);
                }
            }
            case PROCESS_REFUND -> {
                transaction.setStatus(TransactionStatus.FAILED);
                transaction.setRefundProcessed(true);
                transaction.setAdminNotes(normalizedNotes == null || normalizedNotes.isBlank()
                        ? "Refund processed by admin."
                        : normalizedNotes);
            }
            default -> throw new IllegalArgumentException("Unsupported action");
        }

        Transaction updated = transactionRepository.save(transaction);
        adminActionMailService.notifyOrderAction(updated, action);
        return toResponse(updated);
    }

    private AdminOrderResponse toResponse(Transaction transaction) {
        Item item = transaction.getItem();
        return AdminOrderResponse.builder()
                .id(transaction.getId())
                .buyer(transaction.getBuyer() != null ? transaction.getBuyer().getUsername() : "Guest")
                .seller(item != null && item.getUser() != null ? item.getUser().getUsername() : "Unknown")
                .listingType(item != null && item.getItemType() != null ? item.getItemType().name() : "SELL")
                .itemTitle(item != null ? item.getTitle() : null)
                .primaryImage(item != null ? imageStorageService.resolveProductImageUrl(item.getPrimaryImage(), null) : null)
                .secondaryImage(item != null ? imageStorageService.resolveProductImageUrl(item.getSecondaryImage(), null) : null)
                .totalAmount(transaction.getAmount())
                .paymentMethod(transaction.getPaymentMethod() != null ? transaction.getPaymentMethod().name() : "N/A")
                .paymentStatus(transaction.getStatus() != null ? transaction.getStatus().name() : "PENDING")
                .orderStatus(item != null && item.getStatus() != null ? item.getStatus().name() : "PENDING")
                .adminNotes(transaction.getAdminNotes())
                .customerCancellationReason(transaction.getCustomerCancellationReason())
                .cancellationRequested(Boolean.TRUE.equals(transaction.getCancellationRequested()))
                .cancellationApproved(Boolean.TRUE.equals(transaction.getCancellationApproved()))
                .refundProcessed(Boolean.TRUE.equals(transaction.getRefundProcessed()))
                .refundAmount(calculateRefundAmount(transaction.getAmount()))
                .orderedAt(transaction.getCreatedAt())
                .build();
    }

    private int calculateRefundAmount(Integer amount) {
        if (amount == null || amount <= 0) {
            return 0;
        }
        return (int) Math.floor(amount * 0.9d);
    }
}

