package com.sattaPatta.repository;

import com.sattaPatta.entity.CustomerOrder;
import com.sattaPatta.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {
    long countByStatus(OrderStatus status);
}
