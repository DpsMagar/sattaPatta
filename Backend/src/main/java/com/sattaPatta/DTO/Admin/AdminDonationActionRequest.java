package com.sattaPatta.DTO.Admin;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AdminDonationActionRequest {

    @NotBlank(message = "Action is required")
    private String action;
}
