package com.sattaPatta.Repositories;

import com.sattaPatta.Models.PromoUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PromoUsageRepository extends JpaRepository<PromoUsage, Long> {

    @Query("""
            SELECT COALESCE(SUM(pu.tokensUsed), 0)
            FROM PromoUsage pu
            WHERE pu.promoClaim.promoCode.id = :promoCodeId
            """)
    Integer sumTokensUsedByPromoCode(@Param("promoCodeId") Long promoCodeId);

    @Query("""
            SELECT COALESCE(SUM(pu.freeListingsUsed), 0)
            FROM PromoUsage pu
            WHERE pu.promoClaim.promoCode.id = :promoCodeId
            """)
    Integer sumFreeListingsUsedByPromoCode(@Param("promoCodeId") Long promoCodeId);
}
