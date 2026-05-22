package com.sattaPatta.Controller;

import com.sattaPatta.DTO.Security.RegistrationVerificationCodes;
import com.sattaPatta.DTO.Security.RegisterRequest;
import com.sattaPatta.Services.Security.AuthService;
import com.sattaPatta.Services.Security.WhatsAppOtpService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class CustomerAuthController {

    private static final Logger log = LoggerFactory.getLogger(CustomerAuthController.class);

    private final AuthService authService;
    private final WhatsAppOtpService whatsAppOtpService;

    @GetMapping("/login")
    public String loginPage(
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            @RequestParam(value = "registered", required = false) String registered,
            @RequestParam(value = "verified", required = false) String verified,
            @RequestParam(value = "passwordReset", required = false) String passwordReset,
            @RequestParam(value = "oauthError", required = false) String oauthError,
            @RequestParam(value = "verificationError", required = false) String verificationError,
            Model model
    ) {
        model.addAttribute("errorMessage", resolveLoginError(error));
        model.addAttribute("logoutMessage", logout != null ? "You have been logged out" : null);
        model.addAttribute("registeredMessage", registered != null ? "Account created. We sent a verification code to your WhatsApp." : null);
        model.addAttribute("verifiedMessage", verified != null ? "Phone verified. You can log in now." : null);
        model.addAttribute("passwordResetMessage", passwordReset != null ? "Password reset complete. You can log in now." : null);
        model.addAttribute("oauthErrorMessage", oauthError != null ? "Google login could not be completed. Please try again." : null);
        model.addAttribute("verificationErrorMessage", verificationError != null ? "Verification code is invalid or expired." : null);
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        if (!model.containsAttribute("registerRequest")) {
            model.addAttribute("registerRequest", new RegisterRequest());
        }
        return "register";
    }

    @PostMapping("/register")
    public String handleRegister(
            @Valid @ModelAttribute("registerRequest") RegisterRequest registerRequest,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.registerRequest", bindingResult);
            redirectAttributes.addFlashAttribute("registerRequest", registerRequest);
            return "redirect:/register";
        }

        try {
            RegistrationVerificationCodes verificationCodes = authService.register(registerRequest);
            whatsAppOtpService.sendRegistrationOtp(registerRequest.getPhone(), verificationCodes.getPhoneCode());
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("registrationError", ex.getMessage());
            redirectAttributes.addFlashAttribute("registerRequest", registerRequest);
            return "redirect:/register";
        } catch (RuntimeException ex) {
            log.error("Unable to send registration verification code to {}", registerRequest.getPhone(), ex);
            authService.deleteUnverifiedRegistration(registerRequest.getEmail());
            redirectAttributes.addFlashAttribute("registrationError", "Unable to send WhatsApp verification code. Check Twilio settings and try again.");
            redirectAttributes.addFlashAttribute("registerRequest", registerRequest);
            return "redirect:/register";
        }

        redirectAttributes.addAttribute("phone", registerRequest.getPhone());
        return "redirect:/verify-phone";
    }

    @GetMapping("/verify-phone")
    public String verifyPhonePage(
            @RequestParam(value = "phone", required = false) String phone,
            Model model
    ) {
        model.addAttribute("phone", phone);
        return "verify-phone";
    }

    @PostMapping("/verify-phone")
    public String handleVerifyPhone(
            @RequestParam("phone") String phone,
            @RequestParam("code") String code,
            RedirectAttributes redirectAttributes
    ) {
        try {
            authService.verifyPhone(phone, code);
            return "redirect:/login?verified=true";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("verificationError", ex.getMessage());
            redirectAttributes.addAttribute("phone", phone);
            return "redirect:/verify-phone";
        }
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String handleForgotPassword(
            @RequestParam("phone") String phone,
            RedirectAttributes redirectAttributes
    ) {
        try {
            String resetCode = authService.requestPasswordReset(phone);
            if (resetCode != null) {
                whatsAppOtpService.sendPasswordResetOtp(phone, resetCode);
                redirectAttributes.addFlashAttribute("resetInfo", "OTP sent to your WhatsApp.");
            } else {
                redirectAttributes.addFlashAttribute("resetError", "No verified account was found for this phone number.");
            }
        } catch (RuntimeException ex) {
            log.error("Unable to send password reset code to {}", phone, ex);
            redirectAttributes.addFlashAttribute("resetError", "Unable to send OTP. Check the phone number and try again.");
        }

        redirectAttributes.addAttribute("phone", phone);
        return "redirect:/verify-reset-otp";
    }

    @GetMapping("/verify-reset-otp")
    public String verifyResetOtpPage(
            @RequestParam(value = "phone", required = false) String phone,
            Model model
    ) {
        model.addAttribute("phone", phone);
        return "verify-reset-otp";
    }

    @PostMapping("/verify-reset-otp")
    public String handleVerifyResetOtp(
            @RequestParam("phone") String phone,
            @RequestParam("code") String code,
            RedirectAttributes redirectAttributes
    ) {
        try {
            authService.verifyPasswordResetOtp(phone, code);
            redirectAttributes.addAttribute("phone", phone);
            return "redirect:/reset-password";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("resetError", ex.getMessage());
            redirectAttributes.addAttribute("phone", phone);
            return "redirect:/verify-reset-otp";
        }
    }

    @GetMapping("/reset-password")
    public String resetPasswordPage(
            @RequestParam(value = "phone", required = false) String phone,
            Model model
    ) {
        model.addAttribute("phone", phone);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String handleResetPassword(
            @RequestParam("phone") String phone,
            @RequestParam("password") String password,
            @RequestParam("confirmPassword") String confirmPassword,
            RedirectAttributes redirectAttributes
    ) {
        try {
            authService.resetPassword(phone, password, confirmPassword);
            return "redirect:/login?passwordReset=true";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("resetError", ex.getMessage());
            redirectAttributes.addAttribute("phone", phone);
            return "redirect:/reset-password";
        }
    }

    @GetMapping("/verify-email")
    public String verifyEmailPage(
            @RequestParam(value = "email", required = false) String email,
            Model model
    ) {
        model.addAttribute("email", email);
        return "verify-email";
    }

    @PostMapping("/verify-email")
    public String handleVerifyEmail(
            @RequestParam("email") String email,
            @RequestParam("code") String code,
            RedirectAttributes redirectAttributes
    ) {
        try {
            authService.verifyEmail(email, code);
            return "redirect:/login?verified=true";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("verificationError", ex.getMessage());
            redirectAttributes.addAttribute("email", email);
            return "redirect:/verify-email";
        }
    }

    private String resolveLoginError(String error) {
        if (error == null) {
            return null;
        }
        if ("unverified".equals(error)) {
            return "Your phone number is not verified yet. Please verify the code sent to your WhatsApp.";
        }
        return "Invalid phone number or password.";
    }
}
