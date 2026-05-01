package com.sattaPatta.Repositories;

import com.sattaPatta.Enums.PromoClaimStatus;
import com.sattaPatta.Models.PromoClaim;
import com.sattaPatta.Models.PromoCode;
import com.sattaPatta.Models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface PromoClaimRepository extends JpaRepository<PromoClaim, Long> {

    long countByUserAndPromoCode(User user, PromoCode promoCode);

    long count();

    List<PromoClaim> findByPromoCode(PromoCode promoCode);

    List<PromoClaim> findByUserOrderByCreatedAtDesc(User user);

    List<PromoClaim> findTop20ByOrderByCreatedAtDesc();

    java.util.Optional<PromoClaim> findByIdAndUser(Long id, User user);

    @Query("""
            SELECT COALESCE(SUM(pc.remainingTokens), 0)
            FROM PromoClaim pc
            WHERE pc.user = :user
              AND pc.status = :status
              AND pc.remainingTokens > 0
              AND (pc.expiresAt IS NULL OR pc.expiresAt >= :now)
            """)
    Integer sumAvailableTokens(
            @Param("user") User user,
            @Param("status") PromoClaimStatus status,
            @Param("now") LocalDateTime now
    );

    @Query("""
            SELECT COALESCE(SUM(pc.remainingFreeListings), 0)
            FROM PromoClaim pc
            WHERE pc.user = :user
              AND pc.status = :status
              AND pc.remainingFreeListings > 0
              AND (pc.expiresAt IS NULL OR pc.expiresAt >= :now)
            """)
    Integer sumAvailableFreeListings(
            @Param("user") User user,
            @Param("status") PromoClaimStatus status,
            @Param("now") LocalDateTime now
    );

    @Query("""
            SELECT pc
            FROM PromoClaim pc
            WHERE pc.user = :user
              AND pc.status = :status
              AND (pc.remainingTokens > 0 OR pc.remainingFreeListings > 0)
              AND (pc.expiresAt IS NULL OR pc.expiresAt >= :now)
            ORDER BY
              CASE WHEN pc.expiresAt IS NULL THEN 1 ELSE 0 END,
              pc.expiresAt ASC,
              pc.createdAt ASC
            """)
    List<PromoClaim> findConsumableClaims(
            @Param("user") User user,
            @Param("status") PromoClaimStatus status,
            @Param("now") LocalDateTime now
    );

    @Query("""
            SELECT pc
            FROM PromoClaim pc
            WHERE pc.status = :status
              AND (pc.remainingTokens > 0 OR pc.remainingFreeListings > 0)
              AND pc.expiresAt IS NOT NULL
              AND pc.expiresAt < :now
            """)
    List<PromoClaim> findExpiredActiveClaims(
            @Param("status") PromoClaimStatus status,
            @Param("now") LocalDateTime now
    );
}
