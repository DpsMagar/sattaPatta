package com.sattaPatta.Controller.AdminController;

import com.sattaPatta.DTO.Admin.AddBlogSetupRequest;
import com.sattaPatta.DTO.Admin.BlogSetupResponse;
import com.sattaPatta.DTO.Admin.HeroSetupResponse;
import com.sattaPatta.Services.admin.AdminBlogSetupService;
import com.sattaPatta.Services.admin.AdminSettingsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/setups")
@RequiredArgsConstructor
public class AdminSetupController {

    private final AdminSettingsService settingsService;
    private final AdminBlogSetupService blogSetupService;

    @GetMapping("/hero")
    public HeroSetupResponse loadHeroSetup() {
        return settingsService.getHeroSetup();
    }

    @GetMapping("/blog")
    public BlogSetupResponse loadBlogSetup() {
        return blogSetupService.getBlogSetup();
    }

    @PostMapping(value = "/hero", consumes = {"multipart/form-data"})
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

    @PostMapping(value = "/blog", consumes = {"application/json"})
    public ResponseEntity<BlogSetupResponse> updateBlogSetup(
            @Valid @RequestBody AddBlogSetupRequest request
    ) {
        return ResponseEntity.ok(blogSetupService.updateBlogSetup(request));
    }

    @PostMapping(value = "/blog/images/{slot}", consumes = {"multipart/form-data"})
    public ResponseEntity<BlogSetupResponse> updateBlogImage(
            @PathVariable int slot,
            @RequestParam("image") MultipartFile image
    ) {
        return ResponseEntity.ok(blogSetupService.updateBlogImage(slot, image));
    }
}
