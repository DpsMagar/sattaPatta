package com.sattaPatta.Models;

import com.sattaPatta.DTO.Customer.CollectionItemDto;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@SqlResultSetMapping(
        name = "FavoriteCollectionItemMapping",
        classes = @ConstructorResult(
                targetClass = CollectionItemDto.class,
                columns = {
                        @ColumnResult(name = "id", type = Long.class),
                        @ColumnResult(name = "itemId", type = Long.class),
                        @ColumnResult(name = "name", type = String.class),
                        @ColumnResult(name = "priceDisplay", type = String.class),
                        @ColumnResult(name = "imageUrl", type = String.class),
                        @ColumnResult(name = "quantity", type = Integer.class),
                        @ColumnResult(name = "itemStatus", type = String.class)
                }
        )
)
@NamedNativeQuery(
        name = "FavoriteCollectionItemQuery",
        resultSetMapping = "FavoriteCollectionItemMapping",
        query = """
            SELECT
                fi.id AS id,
                i.id AS itemId,
                i.title AS name,
                CONCAT('NPR ', COALESCE(i.price, 0)) AS priceDisplay,
                CASE
                    WHEN i.primary_image IS NULL OR i.primary_image = '' THEN '/images/product-01.jpg'
                    ELSE CONCAT('/images/uploads/', i.primary_image)
                END AS imageUrl,
                NULL AS quantity,
                COALESCE(CAST(i.status AS CHAR), 'PENDING_VERIFICATION') AS itemStatus
            FROM favorite_items fi
            JOIN items i ON i.id = fi.item_id
            WHERE fi.user_id = :userId
              AND i.is_deleted = false
            ORDER BY fi.created_at DESC
        """
)
@Entity
@Table(
        name = "favorite_items",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "item_id"})
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FavoriteItem extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;
}
