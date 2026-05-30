package com.sattaPatta.Models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "donations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Donation extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User user;

    private Integer itemCount;

    @Column(length = 1200)
    private String itemDescription;

    @Column(name = "description", length = 1200)
    private String legacyDescription;

    private Boolean needsWashing;

    private Boolean hasShoesOrAccessories;

    @Column(name = "collection_image", columnDefinition = "TEXT")
    private String collectionImage;

    private String contactName;

    private String contactPhone;

    @Column(length = 500)
    private String pickupAddress;

    private String pickupCity;

    private String pickupArea;

    private String pickupLandmark;

    private LocalDate preferredPickupDate;

    private String preferredPickupWindow;

    @Column(length = 800)
    private String donationNotes;

    private String status; // PENDING, ACCEPTED

    @Column(length = 800)
    private String adminNotes;

    private Integer reward;

    @PrePersist
    @PreUpdate
    void syncLegacyDescription() {
        legacyDescription = itemDescription;
    }
}

