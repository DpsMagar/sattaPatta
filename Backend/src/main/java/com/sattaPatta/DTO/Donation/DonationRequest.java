package com.sattaPatta.DTO.Donation;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@Data
public class DonationRequest {

    @NotNull(message = "Please enter how many items you want to donate")
    @Min(value = 1, message = "Donation must include at least one item")
    private Integer itemCount;

    @NotBlank(message = "Please describe the items")
    @Size(max = 1200, message = "Description must be under 1200 characters")
    private String itemDescription;

    @NotNull(message = "Please choose whether the items need washing")
    private Boolean needsWashing;

    private Boolean hasShoesOrAccessories = false;

    private MultipartFile collectionImageFile;

    @NotBlank(message = "Contact name is required")
    @Size(max = 120, message = "Contact name must be under 120 characters")
    private String contactName;

    @NotBlank(message = "Contact phone is required")
    @Pattern(regexp = "^(98|97|96)\\d{8}$", message = "Enter a valid 10-digit contact phone number")
    private String contactPhone;

    @NotBlank(message = "Pickup address is required")
    @Size(max = 500, message = "Pickup address must be under 500 characters")
    private String pickupAddress;

    @NotBlank(message = "City is required")
    @Size(max = 80, message = "City must be under 80 characters")
    private String pickupCity;

    @NotBlank(message = "Area is required")
    @Size(max = 120, message = "Area must be under 120 characters")
    private String pickupArea;

    @Size(max = 160, message = "Landmark must be under 160 characters")
    private String pickupLandmark;

    @NotNull(message = "Preferred pickup date is required")
    @FutureOrPresent(message = "Pickup date cannot be in the past")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate preferredPickupDate;

    @NotBlank(message = "Preferred pickup time is required")
    private String preferredPickupWindow;

    @Size(max = 800, message = "Notes must be under 800 characters")
    private String donationNotes;
}
