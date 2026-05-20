package com.sattaPatta.Controller;

import com.sattaPatta.DTO.Admin.AdminSettingsResponse;
import com.sattaPatta.DTO.Customer.CollectionSummaryDto;
import com.sattaPatta.Models.User;
import com.sattaPatta.Services.CustomerCollectionService;
import com.sattaPatta.Repositories.UserRepository;
import com.sattaPatta.Services.admin.AdminSettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModelAttributes {

    private final UserRepository userRepository;
    private final AdminSettingsService adminSettingsService;
    private final CustomerCollectionService customerCollectionService;

    @ModelAttribute("isLoggedIn")
    public boolean isLoggedIn() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }

    @ModelAttribute("currentUserName")
    public String currentUserName() {
        User user = resolveCurrentUser();
        return user != null ? user.getUsername() : null;
    }

    @ModelAttribute("currentUserProfile")
    public UserSummary currentUserProfile() {
        User user = resolveCurrentUser();
        if (user == null) {
            return null;
        }

        return new UserSummary(
                user.getUsername(),
                user.getEmail(),
                user.getPhone(),
                user.getRole() != null ? user.getRole().name() : null,
                Boolean.TRUE.equals(user.getEmailVerified())
        );
    }

    @ModelAttribute("platformSettings")
    public AdminSettingsResponse platformSettings() {
        return adminSettingsService.getSettings();
    }

    @ModelAttribute("headerCartSummary")
    public CollectionSummaryDto headerCartSummary() {
        return customerCollectionService.getCartSummaryOrEmpty();
    }

    @ModelAttribute("headerFavoriteSummary")
    public CollectionSummaryDto headerFavoriteSummary() {
        return customerCollectionService.getFavoriteSummaryOrEmpty();
    }

    private User resolveCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return userRepository.findByPhone(authentication.getName()).orElse(null);
    }

    public record UserSummary(
            String username,
            String email,
            String phone,
            String role,
            boolean emailVerified
    ) {
    }
}
