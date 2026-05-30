package com.sattaPatta.Repositories;

import com.sattaPatta.Models.ItemVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ItemVerificationRepository extends JpaRepository<ItemVerification, Long> {
    Optional<ItemVerification> findByItemId(Long itemId);
}
