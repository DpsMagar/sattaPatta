package com.sattaPatta.Controller;

import com.sattaPatta.DTO.Security.AuthRequest;
import com.sattaPatta.DTO.Security.AuthResponse;
import com.sattaPatta.DTO.Security.RegisterRequest;
import com.sattaPatta.DTO.ResponseDto;
import com.sattaPatta.Helper.ResponseHelper;
import com.sattaPatta.Services.Security.AuthService;
import com.sattaPatta.Services.Security.EmailVerificationMailService;
import com.sattaPatta.Services.Security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final JwtService jwtService;
    private final AuthService authService;
    private final EmailVerificationMailService emailVerificationMailService;

    @Value("${app.base-url:http://localhost:8080}")
    private String appBaseUrl;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request, HttpServletRequest httpRequest) {
        try {
            String token = authService.register(request);
            String verificationLink = buildVerificationLink(httpRequest, token);
            emailVerificationMailService.sendVerificationEmail(
                    request.getEmail(),
                    request.getUsername(),
                    verificationLink
            );
            return ResponseHelper.getResponse(200, "User registered successfully. Verification email sent.");
        } catch (IllegalArgumentException e) {
            return ResponseHelper.getResponse(400, e.getMessage());
        } catch (RuntimeException e) {
            log.error("Unable to send verification email to {}", request.getEmail(), e);
            authService.deleteUnverifiedRegistration(request.getEmail());
            return ResponseHelper.getResponse(500, "Unable to send verification email. Check SMTP settings and try again.");
        } catch (Exception e) {
            log.error("Registration failed for {}", request.getEmail(), e);
            return ResponseHelper.getResponse(500, "Registration failed");
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        try {
            AuthResponse auth = authService.login(request);
            return buildLoginResponse(auth);
        } catch (IllegalArgumentException e) {
            return ResponseHelper.getResponse(401, e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseHelper.getResponse(400, "Login failed");
        }
    }

    @PostMapping("/admin/login")
    public ResponseEntity<?> adminLogin(@RequestBody AuthRequest request) {
        System.out.println("This ");
        try {
//            System.out.println("INside");
            AuthResponse auth = authService.loginAdmin(request);
            System.out.println("This is the auth response"+ auth);
            return buildLoginResponse(auth);
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(403).body(
                    ResponseDto.builder()
                            .status(403)
                            .message(e.getMessage())
                            .build()
            );
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            return ResponseEntity.status(401).body(
                    ResponseDto.builder()
                            .status(401)
                            .message(e.getMessage())
                            .build()
            );
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseHelper.getResponse(400, "Admin login failed");
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(HttpServletRequest request) {
        try {
            String refreshToken = jwtService.extractRefreshToken(request);
            String newAccessToken = authService.refresh(refreshToken);

            ResponseCookie newAccessCookie = ResponseCookie.from(
                            "access_token", newAccessToken
                    )
                    .httpOnly(true)
                    .secure(false)
                    .sameSite("Lax")
                    .path("/")
                    .maxAge(15 * 60)
                    .build();

            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, newAccessCookie.toString())
                    .build();

        } catch (IllegalArgumentException e) {
            return ResponseHelper.getResponse(401, e.getMessage());
        } catch (Exception e) {
            return ResponseHelper.getResponse(500, "Token refresh failed");
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        try {
            ResponseCookie clearAccess = ResponseCookie.from(
                            "access_token", ""
                    )
                    .path("/")
                    .maxAge(0)
                    .build();

            ResponseCookie clearRefresh = ResponseCookie.from(
                            "refresh_token", ""
                    )
                    .path("/api/auth/refresh")
                    .maxAge(0)
                    .build();

            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, clearAccess.toString())
                    .header(HttpHeaders.SET_COOKIE, clearRefresh.toString())
                    .body("Logged out");

        } catch (Exception e) {
            return ResponseHelper.getResponse(500, "Logout failed");
        }
    }

    private ResponseEntity<AuthResponse> buildLoginResponse(AuthResponse auth) {
        ResponseCookie accessCookie = ResponseCookie.from(
                        "access_token", auth.getAccessToken()
                )
                .httpOnly(true)
                .secure(false) // true in prod
                .sameSite("Lax")
                .path("/")
                .maxAge(15 * 60)
                .build();

        ResponseCookie refreshCookie = ResponseCookie.from(
                        "refresh_token", auth.getRefreshToken()
                )
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/api/auth/refresh")
                .maxAge(7 * 24 * 60 * 60)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, accessCookie.toString())
                .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
                .body(auth);
    }

    private String buildVerificationLink(HttpServletRequest request, String token) {
        String baseUrl = appBaseUrl == null || appBaseUrl.isBlank()
                ? request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort()
                : appBaseUrl;
        return baseUrl.replaceAll("/+$", "") + request.getContextPath() + "/verify-email?token=" + token;
    }
}
