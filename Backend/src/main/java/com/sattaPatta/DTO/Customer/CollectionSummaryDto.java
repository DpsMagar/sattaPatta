package com.sattaPatta.DTO.Customer;

import java.util.List;

public record CollectionSummaryDto(
        List<CollectionItemDto> items,
        Integer totalCount,
        String totalDisplay
) {
}

