package com.sattaPatta.Models;

import com.sattaPatta.DTO.Admin.DashboardResponseDTO;
import com.sattaPatta.DTO.Admin.OrdersListingDTO;
import com.sattaPatta.DTO.Admin.ProductListingAdminDTO;
import com.sattaPatta.Enums.ItemGender;
import com.sattaPatta.Enums.ItemStatus;
import com.sattaPatta.Enums.ItemType;
import com.sattaPatta.Enums.TransactionStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@SqlResultSetMapping(
        name = "OrdersMapping",
        classes = @ConstructorResult(
                targetClass = DashboardResponseDTO.Orders.class,
                columns = {
                        @ColumnResult(name = "orderId", type = Integer.class),
                        @ColumnResult(name = "ownerName", type = String.class),
                        @ColumnResult(name = "customerName", type = String.class),
                        @ColumnResult(name = "totalPrice", type = Integer.class),
                        @ColumnResult(name = "requested", type = TransactionStatus.class)
                }
        )
)

@SqlResultSetMapping(
        name = "OrdersListingMapping",
        classes = @ConstructorResult(
                targetClass = OrdersListingDTO.class,
                columns = {
                        @ColumnResult(name = "buyer", type = String.class),
                        @ColumnResult(name = "seller", type = String.class),
                        @ColumnResult(name = "type", type = String.class),
                        @ColumnResult(name = "amount", type = Integer.class),
                        @ColumnResult(name = "payment", type = String.class),
                        @ColumnResult(name = "paymentStatus", type = String.class),
                        @ColumnResult(name = "orderStatus", type = String.class),
                        @ColumnResult(name = "orderedAt", type = LocalDateTime.class)
                }
        )
)
@NamedNativeQuery(
        name="OrdersListingQuery",
        resultSetMapping = "OrdersListingMapping",
        query= """
            SELECT
                buyer.username        AS buyer,
                seller.username       AS seller,
                i.item_type           AS type,
                t.amount              AS amount,
                t.payment_method      AS payment,
                t.status              AS paymentStatus,
                i.status              AS orderStatus,
                t.created_at          AS orderedAt
            FROM transactions t
            JOIN users buyer   ON buyer.id = t.buyer_id
            JOIN items i       ON i.id = t.item_id
            JOIN users seller  ON seller.id = i.seller_id
            ORDER BY t.created_at DESC;
            
        
"""
)

@NamedNativeQuery(
        name="adminDashboardQuery",
        resultSetMapping = "OrdersMapping",
        query= """
            SELECT
                                                      t.id AS orderId,
                                                      owner.username AS ownerName,
                                                      customer.username AS customerName,
                                                      t.amount AS totalPrice,
                                                      t.status AS requested
                                                  FROM transactions t
                                                  JOIN users customer ON customer.id = t.user_id
                                                  JOIN items i ON i.id = t.item_id
                                                  JOIN users OWNER ON owner.id = i.user_id
                                                  ORDER BY t.created_at DESC
        
"""
)

@SqlResultSetMapping(
        name = "AdminDashboardProductListingMapping",
        classes = @ConstructorResult(
                targetClass = ProductListingAdminDTO.class,
                columns = {
                        @ColumnResult(name = "orderId", type = Long.class),
                        @ColumnResult(name = "title", type = String.class),
                        @ColumnResult(name = "category", type = String.class),
                        @ColumnResult(name = "sellerName", type = String.class),
                        @ColumnResult(name = "type", type = String.class),
                        @ColumnResult(name = "price", type = Integer.class),
                        @ColumnResult(name = "status", type = ItemStatus.class),
                        @ColumnResult(name = "createdAt", type = LocalDateTime.class)
                }
        )
)
@NamedNativeQuery(
        name = "AdminDashboardProductListingQuery",
        resultSetMapping = "AdminDashboardProductListingMapping",
        query = """
            SELECT
                i.id AS orderId,
                i.title AS title,
                i.category AS category,
                owner.username AS sellerName,
                CASE 
                    WHEN i.is_store = true THEN 'SELL'
                    ELSE 'DONATE'
                END AS type,
                i.price AS price,
                i.status AS status,
                i.created_at AS createdAt
            FROM items i
            JOIN users owner ON owner.id = i.user_id
            ORDER BY i.created_at DESC
        """
)

@Entity
@Table(name = "items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Item extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private StoreSeller seller;

    private Boolean isStore= false;

    @ManyToOne
    private User user;

    @Column(nullable = false)
    private String title;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private Integer price;

    private String category;

    @Enumerated(EnumType.STRING)
    private ItemGender gender;

    @Enumerated(EnumType.STRING)
    private ItemStatus status;

    private Integer itemAge;

    private String primaryImage;
    private String secondaryImage;

    @OneToOne
    private Transaction transactions;

    private Boolean isDeleted= false;

    @Enumerated(EnumType.STRING)
    private ItemType itemType;
}

