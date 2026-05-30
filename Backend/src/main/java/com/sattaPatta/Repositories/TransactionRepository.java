package com.sattaPatta.Repositories;

import com.sattaPatta.DTO.Admin.DashboardRecentOrderRow;
import com.sattaPatta.Enums.TransactionStatus;
import com.sattaPatta.Models.Transaction;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import com.sattaPatta.Models.Item;
import com.sattaPatta.Models.User;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    long countByStatusIn(Collection<TransactionStatus> statuses);
    long countByItemIsNotNullAndStatusIn(Collection<TransactionStatus> statuses);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.createdAt >= :since AND t.status IN :statuses")
    long sumAmountSince(@Param("since") LocalDateTime since, @Param("statuses") Collection<TransactionStatus> statuses);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.item IS NOT NULL AND t.createdAt >= :since AND t.status IN :statuses")
    long sumItemOrderAmountSince(@Param("since") LocalDateTime since, @Param("statuses") Collection<TransactionStatus> statuses);

    List<Transaction> findByCreatedAtGreaterThanEqualOrderByCreatedAtAsc(LocalDateTime since);
    List<Transaction> findByItemIsNotNullAndCreatedAtGreaterThanEqualOrderByCreatedAtAsc(LocalDateTime since);

    List<Transaction> findTop8ByOrderByCreatedAtDesc();
    List<Transaction> findTop8ByItemIsNotNullOrderByCreatedAtDesc();

    @Query(
            nativeQuery = true,
            name = "DashboardRecentOrderNativeQuery"
    )
    List<DashboardRecentOrderRow> findDashboardRecentOrdersNative();

    @EntityGraph(attributePaths = {"buyer", "item", "item.user"})
    List<Transaction> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"buyer", "item", "item.user"})
    List<Transaction> findAllByItemIsNotNullOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"buyer"})
    List<Transaction> findAllByItemIsNullOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"item", "item.user"})
    List<Transaction> findAllByBuyerAndItemIsNotNullAndStatusInOrderByCreatedAtDesc(User buyer, Collection<TransactionStatus> statuses);

    Optional<Transaction> findByIdAndBuyer(Long id, User buyer);
    @EntityGraph(attributePaths = {"buyer", "item", "item.user"})
    List<Transaction> findAllByCancellationRequestedTrueOrderByCreatedAtDesc();
    @EntityGraph(attributePaths = {"buyer", "item", "item.user"})
    List<Transaction> findAllByCancellationApprovedTrueAndRefundProcessedFalseOrderByCreatedAtDesc();

    Optional<Transaction> findByMerchantTransactionUuid(String merchantTransactionUuid);
    List<Transaction> findAllByCheckoutSessionUuid(String checkoutSessionUuid);
    @EntityGraph(attributePaths = {"buyer", "item", "item.user"})
    List<Transaction> findAllByCheckoutSessionUuidOrderByCreatedAtAsc(String checkoutSessionUuid);
    Optional<Transaction> findFirstByBuyerAndItemOrderByCreatedAtDesc(User buyer, Item item);
}

