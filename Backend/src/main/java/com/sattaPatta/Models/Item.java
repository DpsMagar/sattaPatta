package com.sattaPatta.Models;

import com.sattaPatta.DTO.Admin.DashboardResponseDTO;
import com.sattaPatta.DTO.Admin.DashboardTopCategoryRow;
import com.sattaPatta.DTO.Admin.OrdersListingDTO;
import com.sattaPatta.DTO.Admin.ProductListingAdminDTO;
import com.sattaPatta.DTO.Admin.AdminProductResponse;
import com.sattaPatta.DTO.Item.StorefrontQuickViewDto;
import com.sattaPatta.Enums.ItemCategory;
import com.sattaPatta.Enums.ItemGender;
import com.sattaPatta.Enums.ItemStatus;
import com.sattaPatta.Enums.ItemType;
import com.sattaPatta.Enums.TransactionStatus;
import com.sattaPatta.Config.ItemCategoryAttributeConverter;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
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
                CASE
                    WHEN i.category = 'OTHER' THEN COALESCE(NULLIF(i.custom_category, ''), 'Other')
                    WHEN i.category = 'JACKET' THEN 'Jacket'
                    WHEN i.category = 'SHOES' THEN 'Shoes'
                    WHEN i.category = 'PANTS' THEN 'Pants'
                    WHEN i.category = 'SHIRT' THEN 'Shirt'
                    WHEN i.category = 'TSHIRT' THEN 'T-Shirt'
                    WHEN i.category = 'SWEATER' THEN 'Sweater'
                    WHEN i.category = 'DRESS' THEN 'Dress'
                    WHEN i.category = 'SKIRT' THEN 'Skirt'
                    WHEN i.category = 'ACCESSORY' THEN 'Accessory'
                    ELSE 'Other'
                END AS category,
                owner.username AS sellerName,
                CASE
                    WHEN i.item_type IS NOT NULL THEN i.item_type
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
@SqlResultSetMapping(
        name = "StorefrontProductViewMapping",
        classes = @ConstructorResult(
                targetClass = ProductView.class,
                columns = {
                        @ColumnResult(name = "id", type = Long.class),
                        @ColumnResult(name = "name", type = String.class),
                        @ColumnResult(name = "slug", type = String.class),
                        @ColumnResult(name = "priceDisplay", type = String.class),
                        @ColumnResult(name = "primaryImage", type = String.class),
                        @ColumnResult(name = "secondaryImage", type = String.class),
                        @ColumnResult(name = "description", type = String.class),
                        @ColumnResult(name = "category", type = String.class),
                        @ColumnResult(name = "gender", type = String.class),
                        @ColumnResult(name = "listingType", type = String.class),
                        @ColumnResult(name = "itemAgeLabel", type = String.class),
                        @ColumnResult(name = "sellerName", type = String.class),
                        @ColumnResult(name = "detailUrl", type = String.class)
                }
        )
)
@NamedNativeQuery(
        name = "StorefrontProductViewQuery",
        resultSetMapping = "StorefrontProductViewMapping",
        query = """
            SELECT
                i.id AS id,
                i.title AS name,
                CONCAT('item-', i.id) AS slug,
                CONCAT('NPR ', COALESCE(i.price, 0)) AS priceDisplay,
                CASE
                    WHEN i.primary_image IS NULL OR i.primary_image = '' THEN '/images/product-01.jpg'
                    ELSE i.primary_image
                END AS primaryImage,
                CASE
                    WHEN i.secondary_image IS NULL OR i.secondary_image = '' THEN
                        CASE
                            WHEN i.primary_image IS NULL OR i.primary_image = '' THEN '/images/product-01.jpg'
                            ELSE i.primary_image
                        END
                    ELSE i.secondary_image
                END AS secondaryImage,
                COALESCE(NULLIF(i.description, ''), 'Pre-loved piece ready for a new owner.') AS description,
                CASE
                    WHEN i.category = 'OTHER' THEN COALESCE(NULLIF(i.custom_category, ''), 'Other Items')
                    WHEN i.category = 'JACKET' THEN 'Jacket'
                    WHEN i.category = 'SHOES' THEN 'Shoes'
                    WHEN i.category = 'PANTS' THEN 'Pants'
                    WHEN i.category = 'SHIRT' THEN 'Shirt'
                    WHEN i.category = 'TSHIRT' THEN 'T-Shirt'
                    WHEN i.category = 'SWEATER' THEN 'Sweater'
                    WHEN i.category = 'DRESS' THEN 'Dress'
                    WHEN i.category = 'SKIRT' THEN 'Skirt'
                    WHEN i.category = 'ACCESSORY' THEN 'Accessory'
                    ELSE 'Other Items'
                END AS category,
                COALESCE(CAST(i.gender AS CHAR), 'Unisex') AS gender,
                CASE
                    WHEN i.item_type IS NOT NULL THEN CAST(i.item_type AS CHAR)
                    WHEN i.is_store = true THEN 'SELL'
                    ELSE 'DONATE'
                END AS listingType,
                CASE
                    WHEN i.item_age IS NULL THEN 'Age not specified'
                    WHEN i.item_age = 0 THEN 'Recently listed'
                    WHEN i.item_age = 1 THEN '1 month old'
                    ELSE CONCAT(i.item_age, ' months old')
                END AS itemAgeLabel,
                COALESCE(NULLIF(u.username, ''), 'Community Seller') AS sellerName,
                CONCAT('/product-detail?id=', i.id) AS detailUrl
            FROM items i
            LEFT JOIN users u ON u.id = i.user_id
            WHERE i.is_deleted = false
              AND i.status = 'VERIFIED'
              AND (i.item_type IS NULL OR i.item_type <> 'RECYCLE')
            ORDER BY i.created_at DESC
        """
)
@NamedNativeQuery(
        name = "StorefrontProductPageQuery",
        resultSetMapping = "StorefrontProductViewMapping",
        query = """
            SELECT
                i.id AS id,
                i.title AS name,
                CONCAT('item-', i.id) AS slug,
                CONCAT('NPR ', COALESCE(i.price, 0)) AS priceDisplay,
                CASE
                    WHEN i.primary_image IS NULL OR i.primary_image = '' THEN '/images/product-01.jpg'
                    ELSE i.primary_image
                END AS primaryImage,
                CASE
                    WHEN i.secondary_image IS NULL OR i.secondary_image = '' THEN
                        CASE
                            WHEN i.primary_image IS NULL OR i.primary_image = '' THEN '/images/product-01.jpg'
                            ELSE i.primary_image
                        END
                    ELSE i.secondary_image
                END AS secondaryImage,
                COALESCE(NULLIF(i.description, ''), 'Pre-loved piece ready for a new owner.') AS description,
                CASE
                    WHEN i.category = 'OTHER' THEN COALESCE(NULLIF(i.custom_category, ''), 'Other Items')
                    WHEN i.category = 'JACKET' THEN 'Jacket'
                    WHEN i.category = 'SHOES' THEN 'Shoes'
                    WHEN i.category = 'PANTS' THEN 'Pants'
                    WHEN i.category = 'SHIRT' THEN 'Shirt'
                    WHEN i.category = 'TSHIRT' THEN 'T-Shirt'
                    WHEN i.category = 'SWEATER' THEN 'Sweater'
                    WHEN i.category = 'DRESS' THEN 'Dress'
                    WHEN i.category = 'SKIRT' THEN 'Skirt'
                    WHEN i.category = 'ACCESSORY' THEN 'Accessory'
                    ELSE 'Other Items'
                END AS category,
                COALESCE(CAST(i.gender AS CHAR), 'Unisex') AS gender,
                CASE
                    WHEN i.item_type IS NOT NULL THEN CAST(i.item_type AS CHAR)
                    WHEN i.is_store = true THEN 'SELL'
                    ELSE 'DONATE'
                END AS listingType,
                CASE
                    WHEN i.item_age IS NULL THEN 'Age not specified'
                    WHEN i.item_age = 0 THEN 'Recently listed'
                    WHEN i.item_age = 1 THEN '1 month old'
                    ELSE CONCAT(i.item_age, ' months old')
                END AS itemAgeLabel,
                COALESCE(NULLIF(u.username, ''), 'Community Seller') AS sellerName,
                CONCAT('/product-detail?id=', i.id) AS detailUrl
            FROM items i
            LEFT JOIN users u ON u.id = i.user_id
            WHERE i.is_deleted = false
              AND i.status = 'VERIFIED'
              AND (i.item_type IS NULL OR i.item_type <> 'RECYCLE')
              AND (:sellerName IS NULL OR LOWER(COALESCE(u.username, '')) <> LOWER(:sellerName))
              AND (
                  :collection = 'all'
                  OR (:collection = 'accessories' AND i.category = 'ACCESSORY')
                  OR (:collection = 'men' AND i.category <> 'ACCESSORY' AND (i.gender = 'MALE' OR i.gender = 'UNISEX'))
                  OR (:collection = 'women' AND i.category <> 'ACCESSORY' AND (i.gender = 'FEMALE' OR i.gender = 'UNISEX'))
              )
            ORDER BY i.created_at DESC
            LIMIT :limit OFFSET :offset
        """
)
@SqlResultSetMapping(
        name = "StorefrontQuickViewMapping",
        classes = @ConstructorResult(
                targetClass = StorefrontQuickViewDto.class,
                columns = {
                        @ColumnResult(name = "id", type = Long.class),
                        @ColumnResult(name = "name", type = String.class),
                        @ColumnResult(name = "slug", type = String.class),
                        @ColumnResult(name = "priceDisplay", type = String.class),
                        @ColumnResult(name = "primaryImage", type = String.class),
                        @ColumnResult(name = "secondaryImage", type = String.class),
                        @ColumnResult(name = "description", type = String.class),
                        @ColumnResult(name = "category", type = String.class),
                        @ColumnResult(name = "gender", type = String.class),
                        @ColumnResult(name = "listingType", type = String.class),
                        @ColumnResult(name = "itemAgeLabel", type = String.class),
                        @ColumnResult(name = "sellerName", type = String.class),
                        @ColumnResult(name = "detailUrl", type = String.class)
                }
        )
)
@NamedNativeQuery(
        name = "StorefrontQuickViewByIdQuery",
        resultSetMapping = "StorefrontQuickViewMapping",
        query = """
            SELECT
                i.id AS id,
                i.title AS name,
                CONCAT('item-', i.id) AS slug,
                CONCAT('NPR ', COALESCE(i.price, 0)) AS priceDisplay,
                CASE
                    WHEN i.primary_image IS NULL OR i.primary_image = '' THEN '/images/product-01.jpg'
                    ELSE i.primary_image
                END AS primaryImage,
                CASE
                    WHEN i.secondary_image IS NULL OR i.secondary_image = '' THEN
                        CASE
                            WHEN i.primary_image IS NULL OR i.primary_image = '' THEN '/images/product-01.jpg'
                            ELSE i.primary_image
                        END
                    ELSE i.secondary_image
                END AS secondaryImage,
                COALESCE(NULLIF(i.description, ''), 'This pre-loved item is available now in our thrift collection.') AS description,
                CASE
                    WHEN i.category = 'OTHER' THEN COALESCE(NULLIF(i.custom_category, ''), 'Thrift Find')
                    WHEN i.category = 'JACKET' THEN 'Jacket'
                    WHEN i.category = 'SHOES' THEN 'Shoes'
                    WHEN i.category = 'PANTS' THEN 'Pants'
                    WHEN i.category = 'SHIRT' THEN 'Shirt'
                    WHEN i.category = 'TSHIRT' THEN 'T-Shirt'
                    WHEN i.category = 'SWEATER' THEN 'Sweater'
                    WHEN i.category = 'DRESS' THEN 'Dress'
                    WHEN i.category = 'SKIRT' THEN 'Skirt'
                    WHEN i.category = 'ACCESSORY' THEN 'Accessory'
                    ELSE 'Thrift Find'
                END AS category,
                COALESCE(CAST(i.gender AS CHAR), 'Unisex') AS gender,
                CASE
                    WHEN i.item_type IS NOT NULL THEN CAST(i.item_type AS CHAR)
                    WHEN i.is_store = true THEN 'SELL'
                    ELSE 'DONATE'
                END AS listingType,
                CASE
                    WHEN i.item_age IS NULL THEN 'Age not specified'
                    WHEN i.item_age = 0 THEN 'Recently listed'
                    WHEN i.item_age = 1 THEN '1 month old'
                    ELSE CONCAT(i.item_age, ' months old')
                END AS itemAgeLabel,
                COALESCE(NULLIF(u.username, ''), 'Community Seller') AS sellerName,
                CONCAT('/product-detail?id=', i.id) AS detailUrl
            FROM items i
            LEFT JOIN users u ON u.id = i.user_id
            WHERE i.id = :itemId
              AND i.is_deleted = false
              AND i.status = 'VERIFIED'
              AND (i.item_type IS NULL OR i.item_type <> 'RECYCLE')
            LIMIT 1
        """
)
@SqlResultSetMapping(
        name = "AdminProductResponseMapping",
        classes = @ConstructorResult(
                targetClass = AdminProductResponse.class,
                columns = {
                        @ColumnResult(name = "id", type = Long.class),
                        @ColumnResult(name = "title", type = String.class),
                        @ColumnResult(name = "category", type = String.class),
                        @ColumnResult(name = "gender", type = String.class),
                        @ColumnResult(name = "primaryImage", type = String.class),
                        @ColumnResult(name = "secondaryImage", type = String.class),
                        @ColumnResult(name = "seller", type = String.class),
                        @ColumnResult(name = "listingType", type = String.class),
                        @ColumnResult(name = "price", type = Integer.class),
                        @ColumnResult(name = "status", type = String.class),
                        @ColumnResult(name = "createdAt", type = LocalDateTime.class),
                        @ColumnResult(name = "verificationNotes", type = String.class),
                        @ColumnResult(name = "reviewedBy", type = String.class),
                        @ColumnResult(name = "reviewedAt", type = LocalDateTime.class),
                        @ColumnResult(name = "listingTokenCost", type = Integer.class),
                        @ColumnResult(name = "promoTokensUsed", type = Integer.class),
                        @ColumnResult(name = "walletTokensUsed", type = Integer.class),
                        @ColumnResult(name = "listingChargeAppliedAt", type = LocalDateTime.class)
                }
        )
)
@NamedNativeQuery(
        name = "AdminProductsNativeQuery",
        resultSetMapping = "AdminProductResponseMapping",
        query = """
            SELECT
                i.id AS id,
                i.title AS title,
                CASE
                    WHEN i.category = 'OTHER' THEN COALESCE(NULLIF(i.custom_category, ''), 'Other')
                    WHEN i.category = 'JACKET' THEN 'Jacket'
                    WHEN i.category = 'SHOES' THEN 'Shoes'
                    WHEN i.category = 'PANTS' THEN 'Pants'
                    WHEN i.category = 'SHIRT' THEN 'Shirt'
                    WHEN i.category = 'TSHIRT' THEN 'T-Shirt'
                    WHEN i.category = 'SWEATER' THEN 'Sweater'
                    WHEN i.category = 'DRESS' THEN 'Dress'
                    WHEN i.category = 'SKIRT' THEN 'Skirt'
                    WHEN i.category = 'ACCESSORY' THEN 'Accessory'
                    ELSE 'Other'
                END AS category,
                i.gender AS gender,
                i.primary_image AS primaryImage,
                i.secondary_image AS secondaryImage,
                COALESCE(u.username, 'Unknown') AS seller,
                CASE
                    WHEN i.item_type IS NOT NULL THEN i.item_type
                    WHEN i.is_store = true THEN 'SELL'
                    ELSE 'DONATE'
                END AS listingType,
                COALESCE(i.price, 0) AS price,
                COALESCE(i.status, 'PENDING_VERIFICATION') AS status,
                i.created_at AS createdAt,
                latest_iv.remarks AS verificationNotes,
                verifier.username AS reviewedBy,
                latest_iv.created_at AS reviewedAt,
                COALESCE(i.listing_token_cost, 0) AS listingTokenCost,
                COALESCE(i.promo_tokens_used, 0) AS promoTokensUsed,
                COALESCE(i.wallet_tokens_used, 0) AS walletTokensUsed,
                i.listing_charge_applied_at AS listingChargeAppliedAt
            FROM items i
            LEFT JOIN users u ON u.id = i.user_id
            LEFT JOIN item_verifications latest_iv ON latest_iv.id = (
                SELECT iv2.id
                FROM item_verifications iv2
                WHERE iv2.item_id = i.id
                ORDER BY iv2.created_at DESC, iv2.id DESC
                LIMIT 1
            )
            LEFT JOIN users verifier ON verifier.id = latest_iv.admin_id
            WHERE i.is_deleted = false
            ORDER BY i.created_at DESC
        """
)
@SqlResultSetMapping(
        name = "DashboardTopCategoryNativeMapping",
        classes = @ConstructorResult(
                targetClass = DashboardTopCategoryRow.class,
                columns = {
                        @ColumnResult(name = "name", type = String.class),
                        @ColumnResult(name = "listings", type = Long.class)
                }
        )
)
@NamedNativeQuery(
        name = "DashboardTopCategoryNativeQuery",
        resultSetMapping = "DashboardTopCategoryNativeMapping",
        query = """
            SELECT
                CASE
                    WHEN i.category = 'OTHER' THEN COALESCE(NULLIF(i.custom_category, ''), 'Other')
                    WHEN i.category = 'JACKET' THEN 'Jacket'
                    WHEN i.category = 'SHOES' THEN 'Shoes'
                    WHEN i.category = 'PANTS' THEN 'Pants'
                    WHEN i.category = 'SHIRT' THEN 'Shirt'
                    WHEN i.category = 'TSHIRT' THEN 'T-Shirt'
                    WHEN i.category = 'SWEATER' THEN 'Sweater'
                    WHEN i.category = 'DRESS' THEN 'Dress'
                    WHEN i.category = 'SKIRT' THEN 'Skirt'
                    WHEN i.category = 'ACCESSORY' THEN 'Accessory'
                    ELSE 'Uncategorized'
                END AS name,
                COUNT(*) AS listings
            FROM items i
            WHERE i.status = 'VERIFIED'
              AND i.is_deleted = false
              AND (i.item_type IS NULL OR i.item_type <> 'RECYCLE')
            GROUP BY
                CASE
                    WHEN i.category = 'OTHER' THEN COALESCE(NULLIF(i.custom_category, ''), 'Other')
                    WHEN i.category = 'JACKET' THEN 'Jacket'
                    WHEN i.category = 'SHOES' THEN 'Shoes'
                    WHEN i.category = 'PANTS' THEN 'Pants'
                    WHEN i.category = 'SHIRT' THEN 'Shirt'
                    WHEN i.category = 'TSHIRT' THEN 'T-Shirt'
                    WHEN i.category = 'SWEATER' THEN 'Sweater'
                    WHEN i.category = 'DRESS' THEN 'Dress'
                    WHEN i.category = 'SKIRT' THEN 'Skirt'
                    WHEN i.category = 'ACCESSORY' THEN 'Accessory'
                    ELSE 'Uncategorized'
                END
            ORDER BY listings DESC
            LIMIT 4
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

    @Convert(converter = ItemCategoryAttributeConverter.class)
    private ItemCategory category;

    private String customCategory;

    @Enumerated(EnumType.STRING)
    private ItemGender gender;

    @Enumerated(EnumType.STRING)
    private ItemStatus status;

    private Integer itemAge;

    @Column(name = "primary_image", columnDefinition = "TEXT")
    private String primaryImage;

    @Column(name = "secondary_image", columnDefinition = "TEXT")
    private String secondaryImage;

    @OneToMany(mappedBy = "item")
    private List<Transaction> transactions;

    private Boolean isDeleted= false;

    @Enumerated(EnumType.STRING)
    private ItemType itemType;

    @ManyToOne
    private PromoClaim selectedPromoClaim;

    private Integer listingTokenCost;

    private Integer promoTokensUsed;

    private Integer walletTokensUsed;

    private Integer freeListingsUsed;

    private LocalDateTime listingChargeAppliedAt;

    @Transient
    private Integer recycleItemCount;

    @Transient
    private BigDecimal recycleApproxWeightKg;

    @Transient
    private String recycleCondition;

    @Transient
    private String recycleNotes;

    public String getCategoryDisplay() {
        if (ItemCategory.OTHER.equals(category)) {
            return customCategory != null && !customCategory.isBlank() ? customCategory : ItemCategory.OTHER.getLabel();
        }
        return category != null ? category.getLabel() : null;
    }
}


