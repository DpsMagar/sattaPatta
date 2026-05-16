package com.sattaPatta.Controller;

import com.sattaPatta.DTO.Security.RegisterRequest;
import com.sattaPatta.Services.Security.AuthService;
import com.sattaPatta.Services.Security.EmailVerificationMailService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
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
    private final EmailVerificationMailService emailVerificationMailService;

    @Value("${app.base-url:http://localhost:8080}")
    private String appBaseUrl;

    @GetMapping("/login")
    public String loginPage(
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            @RequestParam(value = "registered", required = false) String registered,
            @RequestParam(value = "verified", required = false) String verified,
            @RequestParam(value = "verificationError", required = false) String verificationError,
            Model model
    ) {
        model.addAttribute("errorMessage", resolveLoginError(error));
        model.addAttribute("logoutMessage", logout != null ? "You have been logged out" : null);
        model.addAttribute("registeredMessage", registered != null ? "Account created. We sent a verification link to your email." : null);
        model.addAttribute("verifiedMessage", verified != null ? "Email verified. You can log in now." : null);
        model.addAttribute("verificationErrorMessage", verificationError != null ? "Verification link is invalid or expired." : null);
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
            RedirectAttributes redirectAttributes,
            HttpServletRequest request
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.registerRequest", bindingResult);
            redirectAttributes.addFlashAttribute("registerRequest", registerRequest);
            return "redirect:/register";
        }

        try {
            String token = authService.register(registerRequest);
            String verificationLink = buildVerificationLink(request, token);
            emailVerificationMailService.sendVerificationEmail(
                    registerRequest.getEmail(),
                    registerRequest.getUsername(),
                    verificationLink
            );
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("registrationError", ex.getMessage());
            redirectAttributes.addFlashAttribute("registerRequest", registerRequest);
            return "redirect:/register";
        } catch (RuntimeException ex) {
            log.error("Unable to send verification email to {}", registerRequest.getEmail(), ex);
            authService.deleteUnverifiedRegistration(registerRequest.getEmail());
            redirectAttributes.addFlashAttribute("registrationError", "Unable to send verification email. Check SMTP settings and try again.");
            redirectAttributes.addFlashAttribute("registerRequest", registerRequest);
            return "redirect:/register";
        }

        return "redirect:/login?registered=true";
    }

    @GetMapping("/verify-email")
    public String verifyEmail(
            @RequestParam("token") String token,
            RedirectAttributes redirectAttributes
    ) {
        try {
            authService.verifyEmail(token);
            return "redirect:/login?verified=true";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("verificationErrorDetail", ex.getMessage());
            return "redirect:/login?verificationError=true";
        }
    }

    private String buildVerificationLink(HttpServletRequest request, String token) {
        String baseUrl = appBaseUrl == null || appBaseUrl.isBlank()
                ? request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort()
                : appBaseUrl;
        return baseUrl.replaceAll("/+$", "") + request.getContextPath() + "/verify-email?token=" + token;
    }

    private String resolveLoginError(String error) {
        if (error == null) {
            return null;
        }
        if ("unverified".equals(error)) {
            return "Your email is not verified yet. Please open the verification link sent to your email.";
        }
        return "Invalid phone number or password.";
    }
}
