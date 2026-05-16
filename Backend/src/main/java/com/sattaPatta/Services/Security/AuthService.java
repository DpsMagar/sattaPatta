package com.sattaPatta.Services.Security;

import com.sattaPatta.DTO.Security.AuthRequest;
import com.sattaPatta.DTO.Security.AuthResponse;
import com.sattaPatta.DTO.Security.RegisterRequest;
import com.sattaPatta.Enums.AccountStatus;
import com.sattaPatta.Enums.Role;
import com.sattaPatta.Models.EmailVerificationToken;
import com.sattaPatta.Models.User;
import com.sattaPatta.Repositories.EmailVerificationTokenRepository;
import com.sattaPatta.Repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public String register(RegisterRequest registerRequest) {

        if (!registerRequest.getPassword().equals(registerRequest.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }
        if (registerRequest.getRole() == null ) {
            registerRequest.setRole(Role.USER);
        }
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new IllegalArgumentException("Username already taken");
        }

        if (userRepository.existsByPhone(registerRequest.getPhone())) {
            throw new IllegalArgumentException("Phone number already registered");
        }

        if (userRepository.findByEmailIgnoreCase(registerRequest.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email address already registered");
        }

        User user = User.builder()
                .username(registerRequest.getUsername())
                .phone(registerRequest.getPhone())
                .email(registerRequest.getEmail())
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .role(registerRequest.getRole())
                .accountStatus(AccountStatus.ACTIVE)
                .enabled(false)
                .emailVerified(false)
                .build();

        User savedUser = userRepository.save(user);
        String token = generateUniqueVerificationCode();
        emailVerificationTokenRepository.save(EmailVerificationToken.builder()
                .token(token)
                .user(savedUser)
                .expiresAt(LocalDateTime.now().plusMinutes(15))
                .build());

        return token;
    }

    @Transactional
    public void verifyEmail(String email, String code) {
        EmailVerificationToken verificationToken = emailVerificationTokenRepository.findByUserEmailLatestFirst(email).stream()
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Verification code not found"));

        if (verificationToken.getVerifiedAt() != null) {
            return;
        }

        if (!verificationToken.getToken().equals(code)) {
            throw new IllegalArgumentException("Invalid verification code");
        }

        if (verificationToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Verification code has expired. Please register again or request a new code.");
        }

        User user = verificationToken.getUser();
        user.setEmailVerified(true);
        user.setAccountStatus(AccountStatus.ACTIVE);
        user.setEnabled(true);
        verificationToken.setVerifiedAt(LocalDateTime.now());

        userRepository.save(user);
        emailVerificationTokenRepository.save(verificationToken);
    }

    @Transactional
    public void deleteUnverifiedRegistration(String email) {
        userRepository.findByEmailIgnoreCase(email)
                .filter(user -> !Boolean.TRUE.equals(user.getEmailVerified()))
                .ifPresent(user -> {
                    emailVerificationTokenRepository.deleteByUser(user);
                    userRepository.delete(user);
                });
    }

    public AuthResponse login(AuthRequest request) {
        User user = authenticateAndLoadUser(request);
        return buildAuthResponse(user);
    }

    public AuthResponse loginAdmin(AuthRequest request) {
        System.out.println("1");
        User user = authenticateAndLoadUser(request);
        System.out.println("2");
        if (user.getRole() != Role.ADMIN &&
                user.getRole() != Role.SUPER_ADMIN) {
            throw new AccessDeniedException("User is not authorized to access the admin portal");
        }
        System.out.println("WE are here");
        return buildAuthResponse(user);
    }

    public String refresh(String refreshToken) {

        if (refreshToken == null) {
            throw new RuntimeException("Refresh token missing");
        }

        if (!jwtService.isTokenValid(refreshToken)) {
            throw new RuntimeException("Invalid refresh token");
        }

        String phone = jwtService.extractPhone(refreshToken);

        User user = userRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return jwtService.generateAccessToken(
                user.getPhone(),
                user.getRole().name()
        );
    }

    private User authenticateAndLoadUser(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getPhone(),
                        request.getPassword()
                )
        );

        return userRepository.findByPhone(request.getPhone())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private AuthResponse buildAuthResponse(User user) {
        System.out.println("tokennn");
        String accessToken = jwtService.generateAccessToken(user.getPhone(), user.getRole().name());
        String refreshToken = jwtService.generateRefreshToken(user.getPhone());
        System.out.println("Pass");

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .role(user.getRole().name())
                .username(user.getUsername())
                .phone(user.getPhone())
                .build();
    }

    private String generateUniqueVerificationCode() {
        String code;
        do {
            code = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));
        } while (emailVerificationTokenRepository.findByToken(code).isPresent());
        return code;
    }
}
