package com.sattaPatta.Controller;

import com.sattaPatta.DTO.Security.PendingOAuthUser;
import com.sattaPatta.DTO.Security.RegistrationVerificationCodes;
import com.sattaPatta.Models.User;
import com.sattaPatta.Repositories.UserRepository;
import com.sattaPatta.Services.Security.AuthService;
import com.sattaPatta.Services.Security.CustomUserDetailsService;
import com.sattaPatta.Services.Security.OAuth2LoginSuccessHandler;
import com.sattaPatta.Services.Security.WhatsAppOtpService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class OAuthController {

    private static final String OAUTH_PHONE_SESSION_KEY = "PENDING_OAUTH_PHONE";

    private final AuthService authService;
    private final WhatsAppOtpService whatsAppOtpService;
    private final UserRepository userRepository;
    private final CustomUserDetailsService userDetailsService;
    private final HttpSessionSecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    @GetMapping("/oauth/complete-profile")
    public String completeProfilePage(HttpServletRequest request, Model model) {
        PendingOAuthUser pendingUser = pendingUser(request);
        if (pendingUser == null) {
            return "redirect:/login";
        }
        model.addAttribute("oauthName", pendingUser.name());
        model.addAttribute("oauthEmail", pendingUser.email());
        return "oauth-complete-profile";
    }

    @PostMapping("/oauth/complete-profile")
    public String handleCompleteProfile(
            @RequestParam("phone") String phone,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes
    ) {
        PendingOAuthUser pendingUser = pendingUser(request);
        if (pendingUser == null) {
            return "redirect:/login";
        }

        try {
            RegistrationVerificationCodes codes = authService.completeOAuthRegistration(pendingUser, phone);
            whatsAppOtpService.sendRegistrationOtp(phone, codes.getPhoneCode());
            request.getSession(true).setAttribute(OAUTH_PHONE_SESSION_KEY, phone);
            redirectAttributes.addAttribute("phone", phone);
            return "redirect:/oauth/verify-phone";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("oauthError", ex.getMessage());
            return "redirect:/oauth/complete-profile";
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("oauthError", "Unable to send WhatsApp verification code. Check Twilio settings and try again.");
            return "redirect:/oauth/complete-profile";
        }
    }

    @GetMapping("/oauth/verify-phone")
    public String verifyPhonePage(
            @RequestParam(value = "phone", required = false) String phone,
            HttpServletRequest request,
            Model model
    ) {
        if (pendingUser(request) == null) {
            return "redirect:/login";
        }
        model.addAttribute("phone", phone != null ? phone : request.getSession(true).getAttribute(OAUTH_PHONE_SESSION_KEY));
        return "oauth-verify-phone";
    }

    @PostMapping("/oauth/verify-phone")
    public String handleVerifyPhone(
            @RequestParam("phone") String phone,
            @RequestParam("code") String code,
            HttpServletRequest request,
            HttpServletResponse response,
            RedirectAttributes redirectAttributes
    ) {
        if (pendingUser(request) == null) {
            return "redirect:/login";
        }

        try {
            authService.verifyPhone(phone, code);
            User user = userRepository.findByPhone(phone)
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));
            loginAsLocalUser(user, request, response);
            request.getSession(true).removeAttribute(OAuth2LoginSuccessHandler.PENDING_OAUTH_USER_SESSION_KEY);
            request.getSession(true).removeAttribute(OAUTH_PHONE_SESSION_KEY);
            return "redirect:/account";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("verificationError", ex.getMessage());
            redirectAttributes.addAttribute("phone", phone);
            return "redirect:/oauth/verify-phone";
        }
    }

    private PendingOAuthUser pendingUser(HttpServletRequest request) {
        Object value = request.getSession(true).getAttribute(OAuth2LoginSuccessHandler.PENDING_OAUTH_USER_SESSION_KEY);
        return value instanceof PendingOAuthUser pendingUser ? pendingUser : null;
    }

    private void loginAsLocalUser(User user, HttpServletRequest request, HttpServletResponse response) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getPhone());
        org.springframework.security.authentication.UsernamePasswordAuthenticationToken localAuthentication =
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(localAuthentication);
        SecurityContextHolder.setContext(context);
        request.getSession(true).setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
        securityContextRepository.saveContext(context, request, response);
    }
}
