package com.sattaPatta.Controller.AdminController;

import com.sattaPatta.DTO.Admin.BlogPostsResponse;
import com.sattaPatta.DTO.Admin.HeroSetupResponse;
import com.sattaPatta.DTO.Admin.AboutSetupResponse;
import com.sattaPatta.Models.AboutSetupForm;
import com.sattaPatta.DTO.Admin.SaveBlogPostsRequest;
import com.sattaPatta.Services.BlogPostService;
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
    private final BlogPostService blogPostService;

    @GetMapping("/hero")
    public HeroSetupResponse loadHeroSetup() {
        return settingsService.getHeroSetup();
    }

    @GetMapping("/about")
    public AboutSetupResponse loadAboutSetup() {
        return settingsService.getAboutSetup();
    }

    @GetMapping("/blog")
    public BlogPostsResponse loadBlogSetup() {
        return blogPostService.getBlogPosts();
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

    @PostMapping(value = "/about", consumes = {"multipart/form-data"})
    public ResponseEntity<AboutSetupResponse> updateAboutSetup(
            @RequestParam("storyTitle") String storyTitle,
            @RequestParam("storyParagraphOne") String storyParagraphOne,
            @RequestParam("storyParagraphTwo") String storyParagraphTwo,
            @RequestParam("storyParagraphThree") String storyParagraphThree,
            @RequestParam("missionTitle") String missionTitle,
            @RequestParam("missionParagraph") String missionParagraph,
            @RequestParam("missionQuote") String missionQuote,
            @RequestParam("missionQuoteAuthor") String missionQuoteAuthor,
            @RequestParam(value = "storyImage", required = false) MultipartFile storyImage,
            @RequestParam(value = "missionImage", required = false) MultipartFile missionImage
    ) {
        return ResponseEntity.ok(
                settingsService.updateAboutSetup(
                        AboutSetupForm.builder()
                                .storyTitle(storyTitle)
                                .storyParagraphOne(storyParagraphOne)
                                .storyParagraphTwo(storyParagraphTwo)
                                .storyParagraphThree(storyParagraphThree)
                                .missionTitle(missionTitle)
                                .missionParagraph(missionParagraph)
                                .missionQuote(missionQuote)
                                .missionQuoteAuthor(missionQuoteAuthor)
                                .build(),
                        storyImage,
                        missionImage
                )
        );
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
