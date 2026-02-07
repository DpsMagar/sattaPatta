package com.sattaPatta.Repositories;

import com.sattaPatta.DTO.Admin.OrdersListingDTO;
import com.sattaPatta.Models.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdminRepository extends JpaRepository<Item, Long> {

    @Query(
            nativeQuery = true,
            name = "OrdersListingQuery"
    )
    List<OrdersListingDTO> getAllOrders();
}
