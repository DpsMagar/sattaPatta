package com.sattaPatta.Repositories;

import com.sattaPatta.Enums.ItemStatus;
import com.sattaPatta.Models.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {

    long countByStatus(ItemStatus status);

    @Query("SELECT COUNT(i) FROM Item i WHERE i.stock <= :threshold")
    long countLowStock(@Param("threshold") int threshold);
}

