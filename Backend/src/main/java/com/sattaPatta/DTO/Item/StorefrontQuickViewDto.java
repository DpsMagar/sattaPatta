package com.sattaPatta.DTO.Item;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StorefrontQuickViewDto {
    private Long id;
    private String name;
    private String slug;
    private String priceDisplay;
    private String primaryImage;
    private String secondaryImage;
    private String description;
    private String category;
    private String gender;
    private String listingType;
    private String itemAgeLabel;
    private String sellerName;
    private String detailUrl;
}
