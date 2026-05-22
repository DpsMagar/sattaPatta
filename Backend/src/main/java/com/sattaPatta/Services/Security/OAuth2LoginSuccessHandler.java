package com.sattaPatta.Services.Security;

import com.sattaPatta.DTO.Security.PendingOAuthUser;
import com.sattaPatta.Models.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    public static final String PENDING_OAUTH_USER_SESSION_KEY = "PENDING_OAUTH_USER";

    private final ObjectProvider<AuthService> authServiceProvider;
    private final CustomUserDetailsService userDetailsService;
    private final HttpSessionSecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            org.springframework.security.core.Authentication authentication
    ) throws IOException, ServletException {
        if (!(authentication instanceof OAuth2AuthenticationToken oauthToken)) {
            response.sendRedirect("/login?error=invalid");
            return;
        }

        OAuth2User principal = oauthToken.getPrincipal();
        String provider = oauthToken.getAuthorizedClientRegistrationId().toUpperCase();
        String providerId = principal.getAttribute("sub");
        String email = principal.getAttribute("email");
        Boolean emailVerified = principal.getAttribute("email_verified");
        String name = principal.getAttribute("name");

        if (providerId == null || email == null || email.isBlank()) {
            response.sendRedirect("/login?oauthError=missing_email");
            return;
        }

        PendingOAuthUser pendingUser = new PendingOAuthUser(
                provider,
                providerId,
                email,
                Boolean.TRUE.equals(emailVerified),
                name
        );

        User user = authServiceProvider.getObject().linkOrLoadOAuthUser(pendingUser);
        if (user == null) {
            request.getSession(true).setAttribute(PENDING_OAUTH_USER_SESSION_KEY, pendingUser);
            clearTemporaryOAuthAuthentication(request, response);
            response.sendRedirect("/oauth/complete-profile");
            return;
        }

        if (!Boolean.TRUE.equals(user.getPhoneVerified())) {
            request.getSession(true).setAttribute(PENDING_OAUTH_USER_SESSION_KEY, pendingUser);
            clearTemporaryOAuthAuthentication(request, response);
            response.sendRedirect("/oauth/complete-profile");
            return;
        }

        loginAsLocalUser(user, request, response);
        response.sendRedirect("/");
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
        securityContextRepository.saveContext(context, request, response);
    }

    private void clearTemporaryOAuthAuthentication(HttpServletRequest request, HttpServletResponse response) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
    }
}
