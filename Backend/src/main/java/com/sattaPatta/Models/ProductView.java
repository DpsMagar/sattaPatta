package com.sattaPatta.Models;

import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@Data
@NoArgsConstructor
public class ProductView {
    private Long id;
    private String name;
    private String slug;
    private String priceDisplay;
    private String primaryImage;
    private String secondaryImage;

    public ProductView(Long id, String name, String slug,
                       String priceDisplay, String primaryImage) {
        this.id = id;
        this.name = name;
        this.slug = slug;
        this.priceDisplay = priceDisplay;
        this.primaryImage = primaryImage;
    }
}