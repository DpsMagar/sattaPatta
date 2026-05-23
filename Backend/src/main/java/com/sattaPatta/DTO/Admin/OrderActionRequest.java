package com.sattaPatta.DTO.Admin;

import com.sattaPatta.Enums.OrderAction;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class OrderActionRequest {
    @NotNull(message = "Order action is required")
    private OrderAction action;

    @Size(max = 1000, message = "Notes must be 1000 characters or less")
    private String notes;
}

