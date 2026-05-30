package com.sattaPatta.Repositories;

import com.sattaPatta.Models.Item;
import com.sattaPatta.Models.Recycling;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RecyclingRepository extends JpaRepository<Recycling, Long> {
    Optional<Recycling> findByItem(Item item);

    List<Recycling> findAllByOrderByCreatedAtDesc();
}
