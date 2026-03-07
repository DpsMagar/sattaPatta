package com.sattaPatta.Controller.AdminController;

import com.sattaPatta.DTO.Admin.HeroSetupResponse;
import com.sattaPatta.Services.admin.AdminSettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/setups")
@RequiredArgsConstructor
public class AdminSetupController {

    private final AdminSettingsService settingsService;

    @GetMapping("/hero")
    public HeroSetupResponse loadHeroSetup() {
        return settingsService.getHeroSetup();
    }

    @PutMapping("/hero")
    public ResponseEntity<HeroSetupResponse> updateHeroSetup(
            @RequestParam("landingHeadingOne") String landingHeadingOne,
            @RequestParam("landingSubHeadingOne") String landingSubHeadingOne,
            @RequestParam("landingHeadingTwo") String landingHeadingTwo,
            @RequestParam("landingSubHeadingTwo") String landingSubHeadingTwo,
            @RequestParam(value = "landingImageOne", required = false) MultipartFile landingImageOne,
            @RequestParam(value = "landingImageTwo", required = false) MultipartFile landingImageTwo
    ) {
        return ResponseEntity.ok(
                settingsService.updateHeroSetup(
                        landingHeadingOne,
                        landingSubHeadingOne,
                        landingHeadingTwo,
                        landingSubHeadingTwo,
                        landingImageOne,
                        landingImageTwo
                )
        );
    }
}
