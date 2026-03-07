package com.sattaPatta.Controller.AdminController;

import com.sattaPatta.DTO.Admin.AdminSettingsRequest;
import com.sattaPatta.DTO.Admin.AdminSettingsResponse;
import com.sattaPatta.Services.admin.AdminSettingsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
