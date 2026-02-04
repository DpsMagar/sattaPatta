package com.sattaPatta.Services.AdminReportService;

import com.sattaPatta.Enums.ItemStatus;
import com.sattaPatta.Models.Item;
import com.sattaPatta.Repositories.ItemRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ItemService {

    private final ItemRepository itemRepository;

    public ItemService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    public void approveRejectItems(Long id, Integer flag) {
        Optional<Item> item= itemRepository.findById(id);
        if (item.isPresent()){
            if (flag==1){
                item.get().setStatus(ItemStatus.VERIFIED);
            }else {
                item.get().setStatus(ItemStatus.REMOVED);
                item.get().setIsDeleted(Boolean.TRUE);
            }
            itemRepository.save(item.get());
        }
    }
}
