package com.sattaPatta.Controller.AdminController;

import com.sattaPatta.DTO.Admin.BlogPostsResponse;
import com.sattaPatta.DTO.Admin.HeroSetupResponse;
import com.sattaPatta.DTO.Admin.AboutSetupResponse;
import com.sattaPatta.DTO.Admin.AboutSetupRequest;
import com.sattaPatta.DTO.Admin.HeroSetupRequest;
import com.sattaPatta.DTO.Admin.HeroSetupTwoRequest;
import com.sattaPatta.DTO.Admin.HeroSetupTwoResponse;
import com.sattaPatta.DTO.Admin.SaveBlogPostsRequest;
import com.sattaPatta.Services.BlogPostService;
import com.sattaPatta.Services.admin.AdminSettingsService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;

import java.util.Set;

@RestController
@RequestMapping("/api/admin/setups")
@RequiredArgsConstructor
public class AdminSetupController {

    private final AdminSettingsService settingsService;
    private final BlogPostService blogPostService;
    private final tools.jackson.databind.ObjectMapper objectMapper;
    private final Validator validator;

    @GetMapping("/hero")
    public HeroSetupResponse loadHeroSetup() {
        return settingsService.getHeroSetup();
    }

    @GetMapping("/about")
    public AboutSetupResponse loadAboutSetup() {
        return settingsService.getAboutSetup();
    }

    @GetMapping("/hero-2")
    public HeroSetupTwoResponse loadHeroSetupTwo() {
        return settingsService.getHeroSetupTwo();
    }

    @GetMapping("/blog")
    public BlogPostsResponse loadBlogSetup() {
        return blogPostService.getBlogPosts();
    }

    @PostMapping(value = "/hero", consumes = {"multipart/form-data"})
    public ResponseEntity<HeroSetupResponse> updateHeroSetup(
            @Valid @ModelAttribute HeroSetupRequest request
    ) {
        return ResponseEntity.ok(settingsService.updateHeroSetup(request));
    }

    @PostMapping(value = "/about", consumes = {"multipart/form-data"})
    public ResponseEntity<AboutSetupResponse> updateAboutSetup(
            @Valid @ModelAttribute AboutSetupRequest request
    ) {
        return ResponseEntity.ok(settingsService.updateAboutSetup(request));
    }

    @PostMapping(value = "/hero-2", consumes = {"multipart/form-data"})
    public ResponseEntity<HeroSetupTwoResponse> updateHeroSetupTwo(
            @RequestParam("payload") String payload,
            @RequestParam(value = "image_1", required = false) MultipartFile imageOne,
            @RequestParam(value = "image_2", required = false) MultipartFile imageTwo,
            @RequestParam(value = "image_3", required = false) MultipartFile imageThree
    )  {
        HeroSetupTwoRequest request = objectMapper.readValue(payload, HeroSetupTwoRequest.class);
        Set<ConstraintViolation<HeroSetupTwoRequest>> violations = validator.validate(request);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
        return ResponseEntity.ok(settingsService.updateHeroSetupTwo(request, imageOne, imageTwo, imageThree));
    }

    @PostMapping(value = "/blog", consumes = {"application/json"})
    public ResponseEntity<BlogPostsResponse> updateBlogSetup(
            @Valid @RequestBody SaveBlogPostsRequest request
    ) {
        return ResponseEntity.ok(blogPostService.saveBlogPosts(request));
    }

    @PostMapping(value = "/blog/images/{postId}", consumes = {"multipart/form-data"})
    public ResponseEntity<BlogPostsResponse> updateBlogImage(
            @PathVariable Long postId,
            @RequestParam("image") MultipartFile image
    ) {
        return ResponseEntity.ok(blogPostService.updateBlogImage(postId, image));
    }
}
