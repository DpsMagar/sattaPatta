package com.sattaPatta.Services.admin;

import com.sattaPatta.DTO.Admin.AdminTokenReportResponse;
import com.sattaPatta.Models.PlatformSettings;
import com.sattaPatta.Models.Transaction;
import com.sattaPatta.Repositories.PlatformSettingsRepository;
import com.sattaPatta.Repositories.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminTokenReportService {

    private final TransactionRepository transactionRepository;
    private final PlatformSettingsRepository platformSettingsRepository;

    @Transactional(readOnly = true)
    public List<AdminTokenReportResponse> listTokenReports() {
        int tokenPrice = Math.max(loadTokenPrice(), 1);
        return transactionRepository.findAllByItemIsNullOrderByCreatedAtDesc()
                .stream()
                .map(transaction -> toResponse(transaction, tokenPrice))
                .toList();
    }

    private AdminTokenReportResponse toResponse(Transaction transaction, int tokenPrice) {
        int amount = transaction.getAmount() != null ? transaction.getAmount() : 0;
        int tokenCount = amount > 0 ? amount / tokenPrice : 0;

        return AdminTokenReportResponse.builder()
                .id(transaction.getId())
                .buyer(transaction.getBuyer() != null ? transaction.getBuyer().getUsername() : "Guest")
                .totalAmount(amount)
                .tokenCount(tokenCount)
                .paymentMethod(transaction.getPaymentMethod() != null ? transaction.getPaymentMethod().name() : "N/A")
                .paymentStatus(transaction.getStatus() != null ? transaction.getStatus().name() : "PENDING")
                .orderedAt(transaction.getCreatedAt())
                .build();
    }

    private int loadTokenPrice() {
        return platformSettingsRepository.findTopByOrderByIdAsc()
                .map(PlatformSettings::getTokenPrice)
                .orElse(100);
    }
}
