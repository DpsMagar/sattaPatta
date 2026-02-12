package com.sattaPatta.DTO.Item;

import com.sattaPatta.Enums.ItemType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AddItemRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 120, message = "Title must be shorter than 120 characters")
    private String title;

    @NotBlank(message = "Category is required")
    private String category;

    @NotBlank(message = "Description is required")
    @Size(max = 1000, message = "Description must be under 1000 characters")
    private String description;

    @NotNull(message = "Price is required")
    @Min(value = 0, message = "Price must be positive")
    private Integer price;

    @Min(value = 0, message = "Item age must be positive")
    private Integer itemAge;

    @NotNull(message = "Please choose how you want to list the item")
    private ItemType itemType = ItemType.SELL;
}
