package com.sattaPatta.Repositories;

import com.sattaPatta.Models.TokenTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TokenTransactionRepository extends JpaRepository<TokenTransaction, Long> {
}
