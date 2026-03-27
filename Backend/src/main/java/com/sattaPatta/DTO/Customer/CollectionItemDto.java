package com.sattaPatta.DTO.Customer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CollectionItemDto {
    private Long id;
    private Long itemId;
    private String name;
    private String priceDisplay;
    private String imageUrl;
    private Integer quantity;
    private String itemStatus;
}
