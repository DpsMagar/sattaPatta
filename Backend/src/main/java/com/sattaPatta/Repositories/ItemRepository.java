package com.sattaPatta.Repositories;

import com.sattaPatta.DTO.Admin.DashboardResponseDTO;
import com.sattaPatta.DTO.Admin.ProductListingAdminDTO;
import com.sattaPatta.Enums.ItemStatus;
import com.sattaPatta.Models.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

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

    List<Item> findByIsDeletedFalseOrderByCreatedAtDesc();

    List<Item> findTop10ByIsDeletedFalseOrderByCreatedAtDesc();

    List<Item> findByStatusAndIsDeletedFalse(ItemStatus status);
    java.util.Optional<Item> findByIdAndIsDeletedFalse(Long id);

    List<Item> findByUserOrderByCreatedAtDesc(com.sattaPatta.Models.User user);

    long countByIsDeletedFalse();

    long countByStatusAndIsDeletedFalse(ItemStatus status);

    @Query("SELECT COUNT(DISTINCT i.user.id) FROM Item i WHERE i.status = :status AND i.isDeleted = false")
    long countDistinctSellersByStatus(@Param("status") ItemStatus status);
}
