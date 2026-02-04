package com.sattaPatta.Models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "token_transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TokenTransaction extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User user;

    private int tokensChanged;

    private String reason; // PURCHASE, LISTING, BOOST
}
