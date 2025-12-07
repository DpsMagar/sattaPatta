package com.sattaPatta.Services.Security;

import com.sattaPatta.DTO.Security.AuthRequest;
import com.sattaPatta.DTO.Security.AuthResponse;
import com.sattaPatta.DTO.Security.RegisterRequest;
import com.sattaPatta.Enums.Role;
import com.sattaPatta.Models.User;
import com.sattaPatta.Repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    public void register(RegisterRequest req) {

        if (userRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = User.builder()
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(Role.valueOf(req.getRole()))
                .build();

        userRepository.save(user);
    }

    public AuthResponse login(AuthRequest req) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        req.getEmail(), req.getPassword()
                )
        );


        User user =  userRepository.findByEmail(req.getEmail());

        String access = jwtService.generateAccessToken(
                user.getEmail(), user.getRole().name()
        );

        String refresh = jwtService.generateRefreshToken(user.getEmail());

        return new AuthResponse(access, refresh);
    }
}
