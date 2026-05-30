package com.sattaPatta.DTO.Admin;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AdminRecycleActionRequest {

    @NotBlank(message = "Action is required")
    private String action;
}
