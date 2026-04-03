package com.sattaPatta.DTO.Admin;

import com.sattaPatta.Enums.OrderAction;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderActionRequest {
    @NotNull
    private OrderAction action;

    private String notes;
}

