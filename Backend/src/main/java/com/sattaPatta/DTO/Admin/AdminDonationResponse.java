package com.sattaPatta.DTO.Admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDonationResponse {
    private Long id;
    private String donorName;
    private String donorPhone;
    private Integer itemCount;
    private String itemDescription;
    private Boolean needsWashing;
    private Boolean hasShoesOrAccessories;
    private String collectionImage;
    private String contactName;
    private String contactPhone;
    private String pickupAddress;
    private String pickupCity;
    private String pickupArea;
    private String pickupLandmark;
    private LocalDate preferredPickupDate;
    private String preferredPickupWindow;
    private String donationNotes;
    private String adminNotes;
    private String status;
    private Integer reward;
    private LocalDateTime requestedAt;
    private LocalDateTime updatedAt;
}
