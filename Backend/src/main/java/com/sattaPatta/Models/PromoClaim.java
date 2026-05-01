package com.sattaPatta.Models;

import com.sattaPatta.Enums.PromoClaimStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "promo_claims")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PromoClaim extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(nullable = false)
    private PromoCode promoCode;

    @ManyToOne(optional = false)
    @JoinColumn(nullable = false)
    private User user;

    @Column(nullable = false)
    private int claimedTokens;

    @Column(nullable = false)
    private int remainingTokens;

    @Column(nullable = false)
    private int claimedFreeListings;

    @Column(nullable = false)
    private int remainingFreeListings;

    private LocalDateTime expiresAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PromoClaimStatus status;
}
