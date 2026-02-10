package com.sattaPatta.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
        Long id,
        String name,
        String category,
        String condition,
        BigDecimal price,
        Integer stock,
        String status,
        String description,
        String imageUrl,
        Instant createdAt
) {
}
