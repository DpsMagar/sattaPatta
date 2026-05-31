package com.sattaPatta.Services.admin;

import com.sattaPatta.DTO.Admin.AdminUserResponse;
import com.sattaPatta.Enums.AccountStatus;
import com.sattaPatta.Enums.UserStatusAction;
import com.sattaPatta.Models.User;
import com.sattaPatta.Models.TokenWallet;
import com.sattaPatta.Repositories.UserRepository;
import com.sattaPatta.Repositories.TokenWalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UserRepository userRepository;
    private final TokenWalletRepository tokenWalletRepository;
    private final AdminActionMailService adminActionMailService;

    @Transactional(readOnly = true)
    public List<AdminUserResponse> listUsers() {
        List<User> users = userRepository.findAll();
        Map<Long, Integer> balances = resolveBalances(users);

        return users.stream()
                .map(user -> map(user, balances.getOrDefault(user.getId(), 0)))
                .toList();
    }

    @Transactional
    public AdminUserResponse updateStatus(Long id, UserStatusAction action) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        switch (action) {
            case ACTIVATE -> {
                user.setAccountStatus(AccountStatus.ACTIVE);
                user.setEmailVerified(true);
            }
            case SUSPEND -> user.setAccountStatus(AccountStatus.SUSPENDED);
            case BAN -> user.setAccountStatus(AccountStatus.BANNED);
            default -> throw new IllegalArgumentException("Unsupported action");
        }

        User saved = userRepository.save(user);
        adminActionMailService.notifyUserStatus(saved, action);

        Map<Long, Integer> balances = resolveBalances(List.of(saved));
        return map(saved, balances.getOrDefault(saved.getId(), 0));
    }

    private Map<Long, Integer> resolveBalances(List<User> users) {
        if (users.isEmpty()) {
            return Map.of();
        }

        List<Long> userIds = users.stream().map(User::getId).toList();
        List<TokenWallet> wallets = tokenWalletRepository.findByUserIds(userIds);

        Map<Long, Integer> balanceMap = new HashMap<>();
        wallets.forEach(wallet -> balanceMap.put(wallet.getUser().getId(), wallet.getBalance()));
        return balanceMap;
    }

    private AdminUserResponse map(User user, int tokens) {
        return AdminUserResponse.builder()
                .id(user.getId())
                .name(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .status(user.getAccountStatus())
                .tokens(tokens)
                .registeredAt(user.getCreatedAt())
                .build();
    }
}
