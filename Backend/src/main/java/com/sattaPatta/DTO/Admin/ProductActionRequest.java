package com.sattaPatta.DTO.Admin;

import com.sattaPatta.Enums.ProductAction;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProductActionRequest {
    @NotNull(message = "Product action is required")
    private ProductAction action;

    @Size(max = 1000, message = "Notes must be 1000 characters or less")
    private String notes;
}

