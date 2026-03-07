package com.sattaPatta.Controller;

import com.sattaPatta.DTO.Profile.ProfileUpdateRequest;
import com.sattaPatta.Models.User;
import com.sattaPatta.Repositories.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class ProfileController {

    private final UserRepository userRepository;

    @GetMapping("/account")
    public String accountProfile(Model model) {
        User user = resolveCurrentUser();
        model.addAttribute("profile", user);
        return "account-profile";
    }

    @GetMapping("/account/edit")
    public String editAccount(Model model) {
        User user = resolveCurrentUser();
        if (!model.containsAttribute("profileForm")) {
            ProfileUpdateRequest form = new ProfileUpdateRequest();
            form.setUsername(user.getUsername());
            form.setEmail(user.getEmail());
            form.setPhone(user.getPhone());
            model.addAttribute("profileForm", form);
        }
        return "account-edit";
    }

    @PostMapping("/account/edit")
    public String updateAccount(
            @Valid @ModelAttribute("profileForm") ProfileUpdateRequest profileForm,
            BindingResult bindingResult,
            Model model
    ) {
        User user = resolveCurrentUser();

        validateUnique(profileForm, user, bindingResult);
        if (bindingResult.hasErrors()) {
            return "account-edit";
        }

        user.setUsername(profileForm.getUsername().trim());
        user.setEmail(profileForm.getEmail().trim());
        user.setPhone(profileForm.getPhone().trim());
        userRepository.save(user);
        refreshAuthentication(user.getPhone());

        model.addAttribute("successMessage", "Profile updated successfully.");
        model.addAttribute("profile", user);
        return "account-profile";
    }

    private void validateUnique(ProfileUpdateRequest form, User currentUser, BindingResult bindingResult) {
        String username = form.getUsername().trim();
        String email = form.getEmail().trim();
        String phone = form.getPhone().trim();

        userRepository.findByUsername(username)
                .filter(found -> !found.getId().equals(currentUser.getId()))
                .ifPresent(found -> bindingResult.rejectValue("username", "duplicate", "Username already taken"));

        userRepository.findByPhone(phone)
                .filter(found -> !found.getId().equals(currentUser.getId()))
                .ifPresent(found -> bindingResult.rejectValue("phone", "duplicate", "Phone already registered"));

        userRepository.findByEmailIgnoreCase(email)
                .filter(found -> !found.getId().equals(currentUser.getId()))
                .ifPresent(found -> bindingResult.rejectValue("email", "duplicate", "Email already registered"));
    }

    private User resolveCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalStateException("Not authenticated");
        }

        return userRepository.findByPhone(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("User not found"));
    }

    private void refreshAuthentication(String newPhone) {
        Authentication current = SecurityContextHolder.getContext().getAuthentication();
        if (current == null) {
            return;
        }
        UsernamePasswordAuthenticationToken updated = new UsernamePasswordAuthenticationToken(
                newPhone,
                current.getCredentials(),
                current.getAuthorities()
        );
        updated.setDetails(current.getDetails());
        SecurityContextHolder.getContext().setAuthentication(updated);
    }
}
