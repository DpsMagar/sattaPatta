package com.sattaPatta.Repositories;

import com.sattaPatta.Models.ItemVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ItemVerificationRepository extends JpaRepository<ItemVerification, Long> {
}
