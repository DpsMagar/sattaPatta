package com.sattaPatta.dto;

import com.sattaPatta.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record RecentOrderDto(
        String orderNumber,
        String customerName,
        BigDecimal total,
        BigDecimal marketplaceFee,
        OrderStatus status,
        Instant orderedAt
) {
}
