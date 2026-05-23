package com.sattaPatta.DTO.Admin;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
public class AdminDonationUpdateRequest {
    private String status;

    @Min(value = 0, message = "Reward cannot be negative")
    private Integer reward;

    @Size(max = 800, message = "Admin notes must be under 800 characters")
    private String adminNotes;

    @Size(max = 120, message = "Contact name must be under 120 characters")
    private String contactName;

    @Pattern(regexp = "^(|(?:98|97|96)\\d{8})$", message = "Enter a valid contact phone number")
    private String contactPhone;

    @Size(max = 500, message = "Pickup address must be under 500 characters")
    private String pickupAddress;

    @Size(max = 80, message = "City must be under 80 characters")
    private String pickupCity;

    @Size(max = 120, message = "Area must be under 120 characters")
    private String pickupArea;

    @Size(max = 160, message = "Landmark must be under 160 characters")
    private String pickupLandmark;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate preferredPickupDate;

    @Size(max = 80, message = "Pickup time must be under 80 characters")
    private String preferredPickupWindow;
}
