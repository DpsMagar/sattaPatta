package com.sattaPatta.DTO.Admin;

import com.sattaPatta.Enums.ProductAction;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProductActionRequest {
    @NotNull
    private ProductAction action;
    private String notes;
}

