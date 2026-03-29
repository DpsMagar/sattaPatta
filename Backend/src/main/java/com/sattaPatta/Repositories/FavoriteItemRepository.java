package com.sattaPatta.Repositories;

import com.sattaPatta.DTO.Customer.CollectionItemDto;
import com.sattaPatta.Models.FavoriteItem;
import com.sattaPatta.Models.Item;
import com.sattaPatta.Models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface FavoriteItemRepository extends JpaRepository<FavoriteItem, Long> {
    @Query(
            nativeQuery = true,
            name = "FavoriteCollectionItemQuery"
    )
    List<CollectionItemDto> findCollectionItemsByUserId(Long userId);

    List<FavoriteItem> findByUserOrderByCreatedAtDesc(User user);
    Optional<FavoriteItem> findByIdAndUser(Long id, User user);
    Optional<FavoriteItem> findByUserAndItem(User user, Item item);
    long countByUser(User user);
}
