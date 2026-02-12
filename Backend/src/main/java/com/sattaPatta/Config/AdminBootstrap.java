package com.sattaPatta.Config;

import com.sattaPatta.Enums.AccountStatus;
import com.sattaPatta.Enums.Role;
import com.sattaPatta.Models.User;
import com.sattaPatta.Repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminBootstrap implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        ensureAdmin("9800000001", "admin", "admin@satta.com", "Admin@123");
        ensureAdmin("9801112222", "ops-lead", "ops@satta.com", "OpsLead@2025");
    }

    private void ensureAdmin(String phone, String username, String email, String rawPassword) {
        userRepository.findByPhone(phone).ifPresentOrElse(existing -> {
            existing.setUsername(username);
            existing.setEmail(email);
            existing.setRole(Role.SUPER_ADMIN);
            existing.setAccountStatus(AccountStatus.ACTIVE);
            existing.setEnabled(true);
            existing.setPassword(passwordEncoder.encode(rawPassword));
            userRepository.save(existing);
        }, () -> {
            User admin = User.builder()
                    .username(username)
                    .email(email)
                    .phone(phone)
                    .password(passwordEncoder.encode(rawPassword))
                    .role(Role.SUPER_ADMIN)
                    .accountStatus(AccountStatus.ACTIVE)
                    .enabled(true)
                    .build();
            userRepository.save(admin);
        });
    }
}
