package com.sattaPatta.DTO.Profile;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProfileUpdateRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 80, message = "Name must be 80 characters or less")
    private String username;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    @Size(max = 120, message = "Email must be 120 characters or less")
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^(98|97|96)\\d{8}$", message = "Enter a valid 10-digit phone number")
    private String phone;
}
