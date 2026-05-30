package com.sattaPatta.Models;

import com.sattaPatta.Enums.PromoCodeType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "promo_codes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PromoCode extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String code;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(length = 500)
    private String description;

    @Column(columnDefinition = "TEXT")
    private String image;

    @Enumerated(EnumType.STRING)
    @Column(length = 32)
    private PromoCodeType promoType;

    private Integer tokenValue;

    private Integer freeListingCount;

    private Integer totalQuantity;

    @Column(nullable = false)
    private int collectedCount;

    @Column(nullable = false)
    private int perUserLimit;

    @Column(nullable = false)
    private boolean active;

    private LocalDateTime validFrom;

    private LocalDateTime validUntil;

    @ManyToOne
    private User createdBy;
}
