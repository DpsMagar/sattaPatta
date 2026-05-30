package com.sattaPatta.Controller;

import com.sattaPatta.DTO.External.ExternalOtpMailRequest;
import com.sattaPatta.DTO.ResponseDto;
import com.sattaPatta.Services.ExternalOtpMailService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public/mail")
@RequiredArgsConstructor
public class PublicOtpMailController {

    private final ExternalOtpMailService externalOtpMailService;

    @PostMapping("/otp")
    public ResponseEntity<ResponseDto> sendOtp(
            @RequestHeader(value = "X-External-Mail-Key", required = false) String apiKey,
            @Valid @RequestBody ExternalOtpMailRequest request
    ) {
        try {
            externalOtpMailService.sendOtp(apiKey, request);
            return ResponseEntity.ok(
                    ResponseDto.builder()
                            .status(200)
                            .message("OTP email sent successfully.")
                            .build()
            );
        } catch (SecurityException ex) {
            return ResponseEntity.status(401).body(
                    ResponseDto.builder()
                            .status(401)
                            .message("Unauthorized")
                            .build()
            );
        }
    }
}
