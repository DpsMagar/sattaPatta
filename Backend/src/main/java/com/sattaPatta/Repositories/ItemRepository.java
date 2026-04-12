package com.sattaPatta.Repositories;

import com.sattaPatta.DTO.Admin.DashboardResponseDTO;
import com.sattaPatta.DTO.Admin.DashboardTopCategoryRow;
import com.sattaPatta.DTO.Admin.ProductListingAdminDTO;
import com.sattaPatta.DTO.Admin.AdminProductResponse;
import com.sattaPatta.DTO.Item.StorefrontQuickViewDto;
import com.sattaPatta.Enums.ItemStatus;
import com.sattaPatta.Models.Item;
import com.sattaPatta.Models.ProductView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {

    @Query(
            nativeQuery = true,
            name = "adminDashboardQuery"
    )
    List<DashboardResponseDTO.Orders> getDashboardInfo();

    @Query(
            nativeQuery = true,
            name = "AdminDashboardProductListingQuery"
    )
    List<ProductListingAdminDTO> getDashboardProductInfo();

    @Query(
            nativeQuery = true,
            name = "StorefrontProductViewQuery"
    )
    List<ProductView> listStorefrontProductViews();

    @Query(
            nativeQuery = true,
            name = "StorefrontQuickViewByIdQuery"
    )
    StorefrontQuickViewDto findStorefrontQuickViewById(@Param("itemId") Long itemId);

    @Query(
            nativeQuery = true,
            name = "AdminProductsNativeQuery"
    )
    List<AdminProductResponse> listAdminProductsNative();

    @Query(
            nativeQuery = true,
            name = "DashboardTopCategoryNativeQuery"
    )
    List<DashboardTopCategoryRow> listDashboardTopCategoriesNative();

    List<Item> findByIsDeletedFalseOrderByCreatedAtDesc();

    List<Item> findTop10ByIsDeletedFalseOrderByCreatedAtDesc();

    List<Item> findByStatusAndIsDeletedFalse(ItemStatus status);
    java.util.Optional<Item> findByIdAndIsDeletedFalse(Long id);

    List<Item> findByUserOrderByCreatedAtDesc(com.sattaPatta.Models.User user);

    Optional<Item> findByIdAndUser(Long id, com.sattaPatta.Models.User user);

    long countByIsDeletedFalse();

    long countByStatusAndIsDeletedFalse(ItemStatus status);

    @Query("SELECT COUNT(DISTINCT i.user.id) FROM Item i WHERE i.status = :status AND i.isDeleted = false")
    long countDistinctSellersByStatus(@Param("status") ItemStatus status);
}
