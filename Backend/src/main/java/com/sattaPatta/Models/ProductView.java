package com.sattaPatta.Models;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ProductView {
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

    public ProductView(Long id, String name, String slug,
                       String priceDisplay, String primaryImage, String secondaryImage,
                       String description, String category, String gender,
                       String listingType, String itemAgeLabel, String sellerName, String detailUrl) {
        this.id = id;
        this.name = name;
        this.slug = slug;
        this.priceDisplay = priceDisplay;
        this.primaryImage = primaryImage;
        this.secondaryImage = secondaryImage;
        this.description = description;
        this.category = category;
        this.gender = gender;
        this.listingType = listingType;
        this.itemAgeLabel = itemAgeLabel;
        this.sellerName = sellerName;
        this.detailUrl = detailUrl;
    }
}
