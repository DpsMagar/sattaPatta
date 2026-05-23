package com.sattaPatta.DTO.Security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class AuthRequest {
    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^(98|97|96)\\d{8}$", message = "Enter a valid 10-digit phone number")
    private String phone;

    @NotBlank(message = "Password is required")
    private String password;
}
