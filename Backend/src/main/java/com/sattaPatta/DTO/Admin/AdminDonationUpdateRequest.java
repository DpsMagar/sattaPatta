package com.sattaPatta.DTO.Admin;

import jakarta.validation.constraints.Min;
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

    private String contactName;
    private String contactPhone;
    private String pickupAddress;
    private String pickupCity;
    private String pickupArea;
    private String pickupLandmark;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate preferredPickupDate;

    private String preferredPickupWindow;
}
