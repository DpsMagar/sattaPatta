package com.sattaPatta.DTO.Item;

import com.sattaPatta.Enums.ItemCategory;
import com.sattaPatta.Enums.ItemGender;
import com.sattaPatta.Enums.ItemType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

@Data
public class AddItemRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 120, message = "Title must be shorter than 120 characters")
    private String title;

    private ItemCategory category;

    @Size(max = 100, message = "Custom category must be under 100 characters")
    private String customCategory;

    @NotBlank(message = "Description is required")
    @Size(max = 1000, message = "Description must be under 1000 characters")
    private String description;

    @Min(value = 0, message = "Price must be positive")
    private Integer price;

    @Min(value = 0, message = "Item age must be positive")
    private Integer itemAge;

    @NotNull(message = "Please choose how you want to list the item")
    private ItemType itemType = ItemType.SELL;

    private ItemGender gender = ItemGender.UNISEX;

    @Min(value = 1, message = "Recycle item count must be at least 1")
    private Integer recycleItemCount;

    @DecimalMin(value = "0.1", message = "Approximate clothes weight must be greater than 0")
    private BigDecimal recycleApproxWeightKg;

    @Size(max = 120, message = "Condition must be under 120 characters")
    private String recycleCondition;

    @Size(max = 800, message = "Recycle notes must be under 800 characters")
    private String recycleNotes;

    private Long selectedPromoClaimId;

    private MultipartFile primaryImageFile;

    private MultipartFile secondaryImageFile;
}
