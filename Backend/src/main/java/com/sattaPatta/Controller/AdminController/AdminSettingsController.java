package com.sattaPatta.Controller.AdminController;

import com.sattaPatta.DTO.Admin.AdminSettingsRequest;
import com.sattaPatta.DTO.Admin.AdminSettingsResponse;
import com.sattaPatta.service.admin.AdminSettingsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/settings")
@RequiredArgsConstructor
public class AdminSettingsController {

    private final AdminSettingsService settingsService;

    @GetMapping
    public AdminSettingsResponse loadSettings() {
        return settingsService.getSettings();
    }

    @PutMapping
    public ResponseEntity<AdminSettingsResponse> updateSettings(
            @Valid @RequestBody AdminSettingsRequest request
    ) {
        return ResponseEntity.ok(settingsService.updateSettings(request));
    }

    @PatchMapping("/landing-images")
    public ResponseEntity<AdminSettingsResponse> uploadLandingImages(
            @RequestParam(value = "landingImageOne", required = false) MultipartFile landingImageOne,
            @RequestParam(value = "landingImageTwo", required = false) MultipartFile landingImageTwo
    ) {
        return ResponseEntity.ok(settingsService.updateLandingImages(landingImageOne, landingImageTwo));
    }
}
