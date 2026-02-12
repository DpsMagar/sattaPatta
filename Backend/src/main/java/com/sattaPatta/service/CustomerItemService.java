package com.sattaPatta.service;

import com.sattaPatta.DTO.Item.AddItemRequest;
import com.sattaPatta.Enums.ItemStatus;
import com.sattaPatta.Enums.ItemType;
import com.sattaPatta.Models.Item;
import com.sattaPatta.Models.User;
import com.sattaPatta.Repositories.ItemRepository;
import com.sattaPatta.Repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomerItemService {

    private final ItemRepository itemRepository;
    private final UserRepository userRepository;

    public Item createItem(AddItemRequest request) {
        User user = resolveCurrentUser();

        Item item = Item.builder()
                .user(user)
                .title(request.getTitle())
                .description(request.getDescription())
                .price(request.getPrice())
                .category(request.getCategory())
                .itemAge(request.getItemAge())
                .itemType(request.getItemType())
                .status(ItemStatus.PENDING_VERIFICATION)
                .isStore(ItemType.SELL.equals(request.getItemType()))
                .isDeleted(false)
                .build();

        return itemRepository.save(item);
    }

    private User resolveCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalStateException("You need to be logged in to add an item");
        }

        return userRepository.findByPhone(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Your account could not be found"));
    }
}
