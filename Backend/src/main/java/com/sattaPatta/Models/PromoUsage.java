package com.sattaPatta.Models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "promo_usages")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PromoUsage extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(nullable = false)
    private PromoClaim promoClaim;

    @ManyToOne(optional = false)
    @JoinColumn(nullable = false)
    private Item item;

    @Column(nullable = false)
    private int tokensUsed;

    @Column(nullable = false)
    private int freeListingsUsed;
}
