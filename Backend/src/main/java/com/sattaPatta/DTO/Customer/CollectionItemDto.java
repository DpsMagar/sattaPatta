package com.sattaPatta.DTO.Customer;

public record CollectionItemDto(
        Long id,
        Long itemId,
        String name,
        String priceDisplay,
        String imageUrl,
        Integer quantity,
        String itemStatus
) {
}
