package com.sattaPatta.Services.AdminReportService;

import com.sattaPatta.DTO.Admin.ProductListingAdminDTO;
import com.sattaPatta.Repositories.ItemRepository;
import org.springframework.stereotype.Service;

@Service
public class AdminInfoService {
    private final ItemRepository itemRepository;

    public AdminInfoService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    public ProductListingAdminDTO getDashboardProductInfo() {
        return itemRepository.getDashboardProductInfo();
    }
}
