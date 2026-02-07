package com.sattaPatta.Services.AdminReportService;

import com.sattaPatta.DTO.Admin.OrdersListingDTO;
import com.sattaPatta.DTO.Admin.ProductListingAdminDTO;
import com.sattaPatta.DTO.Admin.UserListing;
import com.sattaPatta.Repositories.AdminRepository;
import com.sattaPatta.Repositories.ItemRepository;
import com.sattaPatta.Repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminInfoService {
    private final ItemRepository itemRepository;
    private final AdminRepository adminRepository;
    private final UserRepository userRepository;

    public AdminInfoService(ItemRepository itemRepository, AdminRepository adminRepository, UserRepository userRepository) {
        this.itemRepository = itemRepository;
        this.adminRepository = adminRepository;
        this.userRepository = userRepository;
    }

    public List<ProductListingAdminDTO> getDashboardProductInfo() {
        return itemRepository.getDashboardProductInfo();
    }

    public List<OrdersListingDTO> getAllOrders() {
        return adminRepository.getAllOrders();
    }

    public List<UserListing> listAllTheUsers() {
        return userRepository.listAllUsers();
    }
}
