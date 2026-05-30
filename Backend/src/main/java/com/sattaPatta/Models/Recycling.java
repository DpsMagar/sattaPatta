package com.sattaPatta.Models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "recycling")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Recycling extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User user;

    @OneToOne
    private Item item;

    private String itemCondition;

    private Integer itemCount;

    @Column(precision = 8, scale = 2)
    private BigDecimal approximateWeightKg;

    @Column(length = 800)
    private String notes;

    @Column(length = 800)
    private String adminNotes;

    private int creditsAwarded;

    private String status;
}

