package com.sattaPatta.DTO.Admin;

import java.time.LocalDateTime;

public record DashboardRecentOrderRow(
        Long orderId,
        String customerName,
        Integer total,
        String status,
        LocalDateTime orderedAt
) {
}

