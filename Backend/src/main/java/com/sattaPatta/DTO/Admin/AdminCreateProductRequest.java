package com.sattaPatta.DTO.Admin;

import com.sattaPatta.Enums.ItemCategory;
import com.sattaPatta.Enums.ItemGender;
import com.sattaPatta.Enums.ItemType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AdminCreateProductRequest {

    @NotBlank(message = "Product name is required")
    @Size(max = 120, message = "Product name must be 120 characters or less")
    private String name;

    @NotNull(message = "Category is required")
    private ItemCategory category;

    @Size(max = 100, message = "Custom category must be 100 characters or less")
    private String customCategory;

    @NotBlank(message = "Description is required")
    @Size(max = 1000, message = "Description must be 1000 characters or less")
    private String description;

    @NotNull(message = "Price is required")
    @Min(value = 0, message = "Price cannot be negative")
    private Integer price;

    @Min(value = 0, message = "Item age cannot be negative")
    private Integer itemAge;

    @NotNull(message = "Listing type is required")
    private ItemType listingType;

    @NotNull(message = "Gender is required")
    private ItemGender gender;

    @Pattern(regexp = "^(|(?:98|97|96)\\d{8})$", message = "Enter a valid seller phone number")
    private String sellerPhone;
}

