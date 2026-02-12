package com.sattaPatta.Services.AdminReportService;

import com.sattaPatta.DTO.Admin.OrdersListingDTO;
import com.sattaPatta.DTO.Admin.ProductListingAdminDTO;
import com.sattaPatta.DTO.Admin.UserListing;
import com.sattaPatta.Models.TokenWallet;
import com.sattaPatta.Models.User;
import com.sattaPatta.Repositories.AdminRepository;
import com.sattaPatta.Repositories.ItemRepository;
import com.sattaPatta.Repositories.TokenWalletRepository;
import com.sattaPatta.Repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminInfoService {
    private final ItemRepository itemRepository;
    private final AdminRepository adminRepository;
    private final UserRepository userRepository;
    private final TokenWalletRepository tokenWalletRepository;

    public AdminInfoService(ItemRepository itemRepository, AdminRepository adminRepository, UserRepository userRepository, TokenWalletRepository tokenWalletRepository) {
        this.itemRepository = itemRepository;
        this.adminRepository = adminRepository;
        this.userRepository = userRepository;
        this.tokenWalletRepository = tokenWalletRepository;
    }

    public List<ProductListingAdminDTO> getDashboardProductInfo() {
        return itemRepository.getDashboardProductInfo();
    }

    public List<OrdersListingDTO> getAllOrders() {
        return adminRepository.getAllOrders();
    }

    public List<UserListing> listAllTheUsers() {
        List<User> users = userRepository.findAll();
        Map<Long, Integer> walletBalances = loadWalletBalances(users);

        return users.stream()
                .map(user -> new UserListing(
                        user.getId(),
                        user.getUsername(),
                        user.getEmail(),
                        user.getRole(),
                        user.getAccountStatus(),
                        walletBalances.getOrDefault(user.getId(), 0),
                        user.getCreatedAt()
                ))
                .collect(Collectors.toList());
    }

    private Map<Long, Integer> loadWalletBalances(List<User> users) {
        if (users.isEmpty()) {
            return Map.of();
        }
        List<Long> userIds = users.stream().map(User::getId).toList();
        List<TokenWallet> wallets = tokenWalletRepository.findByUserIds(userIds);
        Map<Long, Integer> balances = new HashMap<>();
        wallets.forEach(wallet -> balances.put(wallet.getUser().getId(), wallet.getBalance()));
        return balances;
    }
}
