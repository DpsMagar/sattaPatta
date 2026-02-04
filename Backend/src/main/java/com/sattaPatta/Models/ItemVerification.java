package com.sattaPatta.Models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "item_verifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemVerification extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private Item item;

    @ManyToOne
    private User admin;

    private boolean approved;

    private String remarks;
}

