package com.sattaPatta.Repositories;

import com.sattaPatta.Models.CartItem;
import com.sattaPatta.Models.Item;
import com.sattaPatta.Models.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUserOrderByCreatedAtDesc(User user);
    Optional<CartItem> findByUserAndItem(User user, Item item);
    long countByUser(User user);
}

