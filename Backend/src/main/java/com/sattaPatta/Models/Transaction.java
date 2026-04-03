package com.sattaPatta.Models;

import com.sattaPatta.DTO.Admin.DashboardRecentOrderRow;
import com.sattaPatta.Enums.PaymentMethod;
import com.sattaPatta.Enums.TransactionStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@SqlResultSetMapping(
        name = "DashboardRecentOrderNativeMapping",
        classes = @ConstructorResult(
                targetClass = DashboardRecentOrderRow.class,
                columns = {
                        @ColumnResult(name = "orderId", type = Long.class),
                        @ColumnResult(name = "customerName", type = String.class),
                        @ColumnResult(name = "total", type = Integer.class),
                        @ColumnResult(name = "status", type = String.class),
                        @ColumnResult(name = "orderedAt", type = java.time.LocalDateTime.class)
                }
        )
)
@NamedNativeQuery(
        name = "DashboardRecentOrderNativeQuery",
        resultSetMapping = "DashboardRecentOrderNativeMapping",
        query = """
            SELECT
                t.id AS orderId,
                COALESCE(u.username, 'Guest') AS customerName,
                COALESCE(t.amount, 0) AS total,
                COALESCE(t.status, 'PENDING') AS status,
                t.created_at AS orderedAt
            FROM transactions t
            LEFT JOIN users u ON u.id = t.user_id
            WHERE t.item_id IS NOT NULL
            ORDER BY t.created_at DESC
            LIMIT 5
        """
)
@Entity
@Table(name = "transactions",
        uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "item_id"})
        })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User buyer;

    @OneToOne
    private Item item;

    @Column(nullable = false)
    private Integer amount;

    @Column(unique = true)
    private String merchantTransactionUuid;

    private String checkoutSessionUuid;

    private String gatewayReferenceId;

    private String customerName;

    private String customerPhone;

    @Column(length = 500)
    private String deliveryAddress;

    @Column(length = 1000)
    private String deliveryNote;

    @Column(length = 1000)
    private String adminNotes;

    @Column(length = 1000)
    private String customerCancellationReason;

    @Column(nullable = false)
    private Boolean cancellationRequested = false;

    @Column(nullable = false)
    private Boolean cancellationApproved = false;

    @Column(nullable = false)
    private Boolean refundProcessed = false;

    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    private TransactionStatus status;
}

