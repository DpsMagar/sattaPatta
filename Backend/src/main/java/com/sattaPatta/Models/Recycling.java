package com.sattaPatta.Models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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

    private String itemCondition;

    private int creditsAwarded;

    private String status;
}

