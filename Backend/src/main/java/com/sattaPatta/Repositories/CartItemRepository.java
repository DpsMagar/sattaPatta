package com.sattaPatta.Repositories;

import com.sattaPatta.DTO.Customer.CollectionItemDto;
import com.sattaPatta.Models.CartItem;
import com.sattaPatta.Models.Item;
import com.sattaPatta.Models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    @Query(
            nativeQuery = true,
            name = "CartCollectionItemQuery"
    )
    List<CollectionItemDto> findCollectionItemsByUserId(Long userId);

    List<CartItem> findByUserOrderByCreatedAtDesc(User user);
    Optional<CartItem> findByIdAndUser(Long id, User user);
    Optional<CartItem> findByUserAndItem(User user, Item item);
    long countByUser(User user);
    void deleteByUserAndItemIn(User user, List<Item> items);
}
