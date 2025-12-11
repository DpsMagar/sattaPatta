package com.sattaPatta.Controller;

import com.sattaPatta.DTO.Security.AuthRequest;
import com.sattaPatta.DTO.Security.AuthResponse;
import com.sattaPatta.DTO.Security.RegisterRequest;
import com.sattaPatta.Helper.ResponseHelper;
import com.sattaPatta.Services.Security.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Validated @RequestBody RegisterRequest registerRequest) {
        try{
            authService.register(registerRequest);
            return ResponseHelper.getResponse(200,"User registered successfully");
        }catch (Exception e){
            e.printStackTrace();
            return ResponseHelper.getResponseWithError(e);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest authRequest) {
        try{
            AuthResponse authResponse=authService.login(authRequest);
            return ResponseHelper.getResponse(200, "User LoggedIn Successfully",authResponse);
        }catch (Exception e){
            return ResponseHelper.getResponseWithError(e);
        }
    }
}
