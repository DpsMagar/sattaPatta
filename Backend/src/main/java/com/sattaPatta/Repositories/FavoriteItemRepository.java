package com.sattaPatta.Repositories;

import com.sattaPatta.Models.FavoriteItem;
import com.sattaPatta.Models.Item;
import com.sattaPatta.Models.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoriteItemRepository extends JpaRepository<FavoriteItem, Long> {
    List<FavoriteItem> findByUserOrderByCreatedAtDesc(User user);
    Optional<FavoriteItem> findByUserAndItem(User user, Item item);
    long countByUser(User user);
}

