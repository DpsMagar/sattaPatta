package com.sattaPatta.Models;

import com.sattaPatta.Enums.ItemStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Item extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private StoreSeller seller;

    private Boolean isStore= false;

    @Column(nullable = false)
    private String title;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private Integer price;

    private String category;

    @Enumerated(EnumType.STRING)
    private ItemStatus status;

    private Integer itemAge;

    private Integer primaryImage;
    private Integer secondaryImage;
}

