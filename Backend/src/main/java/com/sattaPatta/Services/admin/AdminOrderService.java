package com.sattaPatta.Services.admin;

import com.sattaPatta.DTO.Admin.AdminOrderResponse;
import com.sattaPatta.Enums.ItemStatus;
import com.sattaPatta.Enums.OrderAction;
import com.sattaPatta.Enums.TransactionStatus;
import com.sattaPatta.Models.Item;
import com.sattaPatta.Models.Transaction;
import com.sattaPatta.Repositories.ItemRepository;
import com.sattaPatta.Repositories.TransactionRepository;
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

    @Transactional(readOnly = true)
    public List<AdminOrderResponse> listOrders() {
        return transactionRepository.findAllByItemIsNotNullOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public AdminOrderResponse handleAction(Long id, OrderAction action) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        Item item = transaction.getItem();

        switch (action) {
            case COMPLETE -> {
                transaction.setStatus(TransactionStatus.SUCCESS);
                if (item != null) {
                    item.setStatus(ItemStatus.SOLD);
                    itemRepository.save(item);
                }
            }
            case REFUND -> {
                transaction.setStatus(TransactionStatus.FAILED);
                if (item != null) {
                    item.setStatus(ItemStatus.VERIFIED);
                    item.setIsDeleted(false);
                    itemRepository.save(item);
                }
            }
            default -> throw new IllegalArgumentException("Unsupported action");
        }

        Transaction updated = transactionRepository.save(transaction);
        return toResponse(updated);
    }

    private AdminOrderResponse toResponse(Transaction transaction) {
        Item item = transaction.getItem();
        return AdminOrderResponse.builder()
                .id(transaction.getId())
                .buyer(transaction.getBuyer() != null ? transaction.getBuyer().getUsername() : "Guest")
                .seller(item != null && item.getUser() != null ? item.getUser().getUsername() : "Unknown")
                .listingType(item != null && item.getItemType() != null ? item.getItemType().name() : "SELL")
                .totalAmount(transaction.getAmount())
                .paymentMethod(transaction.getPaymentMethod() != null ? transaction.getPaymentMethod().name() : "N/A")
                .paymentStatus(transaction.getStatus() != null ? transaction.getStatus().name() : "PENDING")
                .orderStatus(item != null && item.getStatus() != null ? item.getStatus().name() : "PENDING")
                .orderedAt(transaction.getCreatedAt())
                .build();
    }
}

