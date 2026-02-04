package com.sattaPatta.Models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "store_sellers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StoreSeller extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

//    @OneToOne(fetch = FetchType.LAZY)
//    @JoinColumn(nullable = false, unique = true)
//    private User user;

    @Column(nullable = false)
    private String storeName;

    private String address;

    private Integer totalItems;
}

