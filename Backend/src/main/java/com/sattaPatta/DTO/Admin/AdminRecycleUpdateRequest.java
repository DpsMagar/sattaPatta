package com.sattaPatta.DTO.Admin;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AdminRecycleUpdateRequest {
    private String status;

    @Min(value = 0, message = "Credits cannot be negative")
    private Integer creditsAwarded;

    @Min(value = 1, message = "Item count must be at least 1")
    private Integer itemCount;

    @DecimalMin(value = "0.1", message = "Approximate weight must be greater than 0")
    private BigDecimal approximateWeightKg;

    @Size(max = 120, message = "Condition must be under 120 characters")
    private String itemCondition;

    @Size(max = 800, message = "Notes must be under 800 characters")
    private String notes;

    @Size(max = 800, message = "Admin notes must be under 800 characters")
    private String adminNotes;
}
