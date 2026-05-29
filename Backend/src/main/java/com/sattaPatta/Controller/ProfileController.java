package com.sattaPatta.Controller;

import com.sattaPatta.DTO.Profile.ProfileUpdateRequest;
import com.sattaPatta.Enums.TransactionStatus;
import com.sattaPatta.Models.Item;
import com.sattaPatta.Models.Transaction;
import com.sattaPatta.Models.User;
import com.sattaPatta.Repositories.TransactionRepository;
import com.sattaPatta.Repositories.UserRepository;
import com.sattaPatta.Services.Security.AuthService;
import com.sattaPatta.Services.Security.EmailVerificationMailService;
import com.sattaPatta.Services.ImageStorageService;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.EnumSet;
import java.util.List;
import java.time.LocalDateTime;

@Controller
@RequiredArgsConstructor
public class ProfileController {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final AuthService authService;
    private final EmailVerificationMailService emailVerificationMailService;
    private final ImageStorageService imageStorageService;

    @GetMapping("/account")
    public String accountProfile(Model model) {
        User user = resolveCurrentUser();
        model.addAttribute("profile", user);
        model.addAttribute("orderedItems", loadSuccessfulOrders(user));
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
        model.addAttribute("profile", user);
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

        String updatedEmail = profileForm.getEmail().trim();
        boolean emailChanged = !user.getEmail().equalsIgnoreCase(updatedEmail);

        user.setUsername(profileForm.getUsername().trim());
        user.setEmail(updatedEmail);
        if (emailChanged) {
            user.setEmailVerified(false);
        }
        user.setPhone(profileForm.getPhone().trim());
        userRepository.save(user);
        refreshAuthentication(user.getPhone());

        model.addAttribute("successMessage", "Profile updated successfully.");
        model.addAttribute("profile", user);
        model.addAttribute("orderedItems", loadSuccessfulOrders(user));
        return "account-profile";
    }

    @PostMapping("/account/email-verification/send")
    public String sendEmailVerification(RedirectAttributes redirectAttributes) {
        User user = resolveCurrentUser();

        if (Boolean.TRUE.equals(user.getEmailVerified())) {
            redirectAttributes.addFlashAttribute("successMessage", "Your email is already verified.");
            return "redirect:/account";
        }

        try {
            String code = authService.createEmailVerificationCode(user);
            emailVerificationMailService.sendVerificationEmail(user.getEmail(), user.getUsername(), code);
            redirectAttributes.addFlashAttribute("successMessage", "Email verification code sent.");
            return "redirect:/account/email-verification";
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Unable to send email verification code. Check your email address and try again.");
            return "redirect:/account";
        }
    }

    @GetMapping("/account/email-verification")
    public String emailVerificationPage(Model model) {
        User user = resolveCurrentUser();
        model.addAttribute("email", user.getEmail());
        return "account-verify-email";
    }

    @PostMapping("/account/email-verification")
    public String verifyAccountEmail(
            @RequestParam("code") String code,
            RedirectAttributes redirectAttributes
    ) {
        User user = resolveCurrentUser();
        try {
            authService.verifyEmail(user.getEmail(), code);
            redirectAttributes.addFlashAttribute("successMessage", "Email verified successfully.");
            return "redirect:/account";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("verificationError", ex.getMessage());
            return "redirect:/account/email-verification";
        }
    }

    @PostMapping("/account/orders/{id}/cancel")
    public String cancelOrder(
            @PathVariable Long id,
            @RequestParam("reason") String reason,
            RedirectAttributes redirectAttributes
    ) {
        User user = resolveCurrentUser();
        Transaction transaction = transactionRepository.findByIdAndBuyer(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        String normalizedReason = reason == null ? "" : reason.trim();

        if (transaction.getItem() == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Only marketplace item orders can request cancellation.");
            return "redirect:/account";
        }

        if (transaction.getStatus() != TransactionStatus.SUCCESS && transaction.getStatus() != TransactionStatus.PAID) {
            redirectAttributes.addFlashAttribute("errorMessage", "Only successful orders can request cancellation.");
            return "redirect:/account";
        }

        if (Boolean.TRUE.equals(transaction.getCancellationRequested())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cancellation has already been requested for this order.");
            return "redirect:/account";
        }

        if (normalizedReason.isBlank()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cancellation reason is required.");
            return "redirect:/account";
        }

        transaction.setCancellationRequested(true);
        transaction.setAdminNotes("Cancellation requested by customer.");
        transaction.setCustomerCancellationReason(normalizedReason);
        transactionRepository.save(transaction);

        redirectAttributes.addFlashAttribute("successMessage", "Cancellation request submitted successfully.");
        return "redirect:/account";
    }

    private List<OrderedItemView> loadSuccessfulOrders(User user) {
        return transactionRepository.findAllByBuyerAndItemIsNotNullAndStatusInOrderByCreatedAtDesc(
                        user,
                        EnumSet.of(TransactionStatus.SUCCESS, TransactionStatus.PAID, TransactionStatus.FAILED)
                ).stream()
                .filter(transaction -> transaction.getItem() != null)
                .filter(transaction -> transaction.getItem().getUser() == null
                        || !transaction.getItem().getUser().getId().equals(user.getId()))
                .filter(transaction ->
                        transaction.getStatus() == TransactionStatus.SUCCESS
                                || transaction.getStatus() == TransactionStatus.PAID
                                || Boolean.TRUE.equals(transaction.getCancellationRequested())
                                || Boolean.TRUE.equals(transaction.getCancellationApproved())
                                || Boolean.TRUE.equals(transaction.getRefundProcessed()))
                .map(this::toOrderedItemView)
                .toList();
    }

    private OrderedItemView toOrderedItemView(Transaction transaction) {
        Item item = transaction.getItem();
        String imageUrl = "/images/product-01.jpg";
        if (item != null && item.getPrimaryImage() != null && !item.getPrimaryImage().isBlank()) {
            imageUrl = imageStorageService.resolveProductImageUrl(item.getPrimaryImage());
        }

        return new OrderedItemView(
                transaction.getId(),
                item != null ? item.getTitle() : "Purchased item",
                imageUrl,
                item != null && item.getUser() != null ? item.getUser().getUsername() : "Seller",
                transaction.getAmount(),
                transaction.getPaymentMethod() != null ? transaction.getPaymentMethod().name() : "N/A",
                transaction.getStatus() != null ? transaction.getStatus().name() : "PENDING",
                transaction.getCreatedAt(),
                (transaction.getStatus() == TransactionStatus.SUCCESS || transaction.getStatus() == TransactionStatus.PAID)
                        && !Boolean.TRUE.equals(transaction.getCancellationRequested())
                        && !Boolean.TRUE.equals(transaction.getCancellationApproved()),
                Boolean.TRUE.equals(transaction.getCancellationRequested()),
                Boolean.TRUE.equals(transaction.getCancellationApproved()),
                Boolean.TRUE.equals(transaction.getRefundProcessed())
        );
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

    public record OrderedItemView(
            Long orderId,
            String itemTitle,
            String imageUrl,
            String sellerName,
            Integer totalAmount,
            String paymentMethod,
            String paymentStatus,
            LocalDateTime orderedAt,
            boolean canCancel,
            boolean cancellationRequested,
            boolean cancellationApproved,
            boolean refundProcessed
    ) {
    }
}
