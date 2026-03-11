package com.sattaPatta.Services.admin;

import com.sattaPatta.DTO.Admin.AddBlogSetupRequest;
import com.sattaPatta.DTO.Admin.BlogSetupResponse;
import com.sattaPatta.Models.BlogSetup;
import com.sattaPatta.Repositories.BlogSetupRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AdminBlogSetupService {

    private static final String UPLOAD_DIR = "src/main/resources/static/images/uploads";
    private static final String DEFAULT_BLOG_POST_ONE_TITLE = "How to Build a Thrifted Capsule Wardrobe That Feels Premium";
    private static final String DEFAULT_BLOG_POST_ONE_EXCERPT = "Start with heavyweight basics, neutral layers, and one standout vintage piece so your second-hand wardrobe feels curated, wearable, and far more expensive than it was.";
    private static final String DEFAULT_BLOG_POST_ONE_CATEGORY = "Thrift Tips";
    private static final String DEFAULT_BLOG_POST_ONE_AUTHOR = "SattaPatta Editorial";
    private static final String DEFAULT_BLOG_POST_ONE_DATE = "12 Mar 2026";
    private static final String DEFAULT_BLOG_POST_ONE_COMMENTS = "12 Comments";
    private static final String DEFAULT_BLOG_POST_TWO_TITLE = "Vintage Denim Picks That Instantly Upgrade a Resale Rotation";
    private static final String DEFAULT_BLOG_POST_TWO_EXCERPT = "Washed black jeans, broken-in truckers, and high-rise blue denim are still the fastest way to give everyday outfits character without overcomplicating the fit.";
    private static final String DEFAULT_BLOG_POST_TWO_CATEGORY = "Vintage Finds";
    private static final String DEFAULT_BLOG_POST_TWO_AUTHOR = "SattaPatta Editorial";
    private static final String DEFAULT_BLOG_POST_TWO_DATE = "09 Mar 2026";
    private static final String DEFAULT_BLOG_POST_TWO_COMMENTS = "8 Comments";
    private static final String DEFAULT_BLOG_POST_THREE_TITLE = "Upcycling Oversized Shirts Into Everyday Streetwear Layers";
    private static final String DEFAULT_BLOG_POST_THREE_EXCERPT = "A sharper hem, cleaner buttons, and one strong base layer can turn oversized thrift-store shirts into reliable wardrobe pieces without stripping away the vintage feel.";
    private static final String DEFAULT_BLOG_POST_THREE_CATEGORY = "Upcycling";
    private static final String DEFAULT_BLOG_POST_THREE_AUTHOR = "SattaPatta Editorial";
    private static final String DEFAULT_BLOG_POST_THREE_DATE = "05 Mar 2026";
    private static final String DEFAULT_BLOG_POST_THREE_COMMENTS = "5 Comments";
    private static final String DEFAULT_BLOG_CATEGORIES = "Thrift Tips, Vintage Finds, Upcycling, Sustainable Style, Wardrobe Basics";
    private static final String DEFAULT_BLOG_TAGS = "thrifting, vintage denim, layered fits, resale finds, closet refresh";

    private final BlogSetupRepository blogSetupRepository;
    private final EntityManager entityManager;

    @Transactional(readOnly = true)
    public BlogSetupResponse getBlogSetup() {
        if (blogSetupRepository.findTopByOrderByIdAsc().isEmpty()) {
            return toResponse(defaultSetup());
        }
        return (BlogSetupResponse) entityManager
                .createNamedQuery("BlogSetup.loadBlogSetup")
                .getSingleResult();
    }

    @Transactional
    public BlogSetupResponse updateBlogSetup(AddBlogSetupRequest request) {
        BlogSetup settings = ensureExists();
        settings.setBlogPostOneTitle(request.getBlogPostOneTitle());
        settings.setBlogPostOneExcerpt(request.getBlogPostOneExcerpt());
        settings.setBlogPostOneCategory(request.getBlogPostOneCategory());
        settings.setBlogPostOneAuthor(request.getBlogPostOneAuthor());
        settings.setBlogPostOneDate(request.getBlogPostOneDate());
        settings.setBlogPostOneComments(request.getBlogPostOneComments());
        settings.setBlogPostTwoTitle(request.getBlogPostTwoTitle());
        settings.setBlogPostTwoExcerpt(request.getBlogPostTwoExcerpt());
        settings.setBlogPostTwoCategory(request.getBlogPostTwoCategory());
        settings.setBlogPostTwoAuthor(request.getBlogPostTwoAuthor());
        settings.setBlogPostTwoDate(request.getBlogPostTwoDate());
        settings.setBlogPostTwoComments(request.getBlogPostTwoComments());
        settings.setBlogPostThreeTitle(request.getBlogPostThreeTitle());
        settings.setBlogPostThreeExcerpt(request.getBlogPostThreeExcerpt());
        settings.setBlogPostThreeCategory(request.getBlogPostThreeCategory());
        settings.setBlogPostThreeAuthor(request.getBlogPostThreeAuthor());
        settings.setBlogPostThreeDate(request.getBlogPostThreeDate());
        settings.setBlogPostThreeComments(request.getBlogPostThreeComments());
        settings.setBlogCategories(request.getBlogCategories());
        settings.setBlogTags(request.getBlogTags());

        blogSetupRepository.save(settings);
        entityManager.flush();
        return getBlogSetup();
    }

    @Transactional
    public BlogSetupResponse updateBlogImage(int slot, MultipartFile image) {
        if (slot < 1 || slot > 3) {
            throw new IllegalArgumentException("slot must be between 1 and 3");
        }
        BlogSetup settings = ensureExists();
        String filename = storeImage(image, "BlogPost" + slot);

        if (filename == null) {
            throw new IllegalArgumentException("Image is required");
        }

        if (slot == 1) {
            deletePreviousIfDifferent(settings.getBlogPostOneImage(), filename);
            settings.setBlogPostOneImage(filename);
        } else if (slot == 2) {
            deletePreviousIfDifferent(settings.getBlogPostTwoImage(), filename);
            settings.setBlogPostTwoImage(filename);
        } else {
            deletePreviousIfDifferent(settings.getBlogPostThreeImage(), filename);
            settings.setBlogPostThreeImage(filename);
        }

        blogSetupRepository.save(settings);
        entityManager.flush();
        return getBlogSetup();
    }

    private BlogSetup ensureExists() {
        return blogSetupRepository.findTopByOrderByIdAsc()
                .orElseGet(() -> blogSetupRepository.save(defaultSetup()));
    }

    private BlogSetup defaultSetup() {
        return BlogSetup.builder()
                .blogPostOneTitle(DEFAULT_BLOG_POST_ONE_TITLE)
                .blogPostOneExcerpt(DEFAULT_BLOG_POST_ONE_EXCERPT)
                .blogPostOneCategory(DEFAULT_BLOG_POST_ONE_CATEGORY)
                .blogPostOneAuthor(DEFAULT_BLOG_POST_ONE_AUTHOR)
                .blogPostOneDate(DEFAULT_BLOG_POST_ONE_DATE)
                .blogPostOneComments(DEFAULT_BLOG_POST_ONE_COMMENTS)
                .blogPostTwoTitle(DEFAULT_BLOG_POST_TWO_TITLE)
                .blogPostTwoExcerpt(DEFAULT_BLOG_POST_TWO_EXCERPT)
                .blogPostTwoCategory(DEFAULT_BLOG_POST_TWO_CATEGORY)
                .blogPostTwoAuthor(DEFAULT_BLOG_POST_TWO_AUTHOR)
                .blogPostTwoDate(DEFAULT_BLOG_POST_TWO_DATE)
                .blogPostTwoComments(DEFAULT_BLOG_POST_TWO_COMMENTS)
                .blogPostThreeTitle(DEFAULT_BLOG_POST_THREE_TITLE)
                .blogPostThreeExcerpt(DEFAULT_BLOG_POST_THREE_EXCERPT)
                .blogPostThreeCategory(DEFAULT_BLOG_POST_THREE_CATEGORY)
                .blogPostThreeAuthor(DEFAULT_BLOG_POST_THREE_AUTHOR)
                .blogPostThreeDate(DEFAULT_BLOG_POST_THREE_DATE)
                .blogPostThreeComments(DEFAULT_BLOG_POST_THREE_COMMENTS)
                .blogCategories(DEFAULT_BLOG_CATEGORIES)
                .blogTags(DEFAULT_BLOG_TAGS)
                .build();
    }

    private BlogSetupResponse toResponse(BlogSetup setup) {
        return BlogSetupResponse.builder()
                .blogPostOneTitle(setup.getBlogPostOneTitle())
                .blogPostOneExcerpt(setup.getBlogPostOneExcerpt())
                .blogPostOneCategory(setup.getBlogPostOneCategory())
                .blogPostOneAuthor(setup.getBlogPostOneAuthor())
                .blogPostOneDate(setup.getBlogPostOneDate())
                .blogPostOneComments(setup.getBlogPostOneComments())
                .blogPostOneImage(resolveImage(setup.getBlogPostOneImage(), "/images/blog-04.jpg"))
                .blogPostTwoTitle(setup.getBlogPostTwoTitle())
                .blogPostTwoExcerpt(setup.getBlogPostTwoExcerpt())
                .blogPostTwoCategory(setup.getBlogPostTwoCategory())
                .blogPostTwoAuthor(setup.getBlogPostTwoAuthor())
                .blogPostTwoDate(setup.getBlogPostTwoDate())
                .blogPostTwoComments(setup.getBlogPostTwoComments())
                .blogPostTwoImage(resolveImage(setup.getBlogPostTwoImage(), "/images/blog-05.jpg"))
                .blogPostThreeTitle(setup.getBlogPostThreeTitle())
                .blogPostThreeExcerpt(setup.getBlogPostThreeExcerpt())
                .blogPostThreeCategory(setup.getBlogPostThreeCategory())
                .blogPostThreeAuthor(setup.getBlogPostThreeAuthor())
                .blogPostThreeDate(setup.getBlogPostThreeDate())
                .blogPostThreeComments(setup.getBlogPostThreeComments())
                .blogPostThreeImage(resolveImage(setup.getBlogPostThreeImage(), "/images/blog-06.jpg"))
                .blogCategories(setup.getBlogCategories())
                .blogTags(setup.getBlogTags())
                .build();
    }

    private String resolveImage(String image, String fallback) {
        if (image == null || image.isBlank()) {
            return fallback;
        }
        if (image.startsWith("/images/") || image.startsWith("http://") || image.startsWith("https://")) {
            return image;
        }
        return "/images/uploads/" + image;
    }

    private String storeImage(MultipartFile file, String preferredBaseName) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.toLowerCase(Locale.ENGLISH).startsWith("image/")) {
            throw new IllegalArgumentException("Only image uploads are allowed");
        }

        String originalName = file.getOriginalFilename();
        String extension = "";
        if (originalName != null && originalName.contains(".")) {
            extension = originalName.substring(originalName.lastIndexOf(".")).toLowerCase(Locale.ENGLISH);
        }

        String filename = preferredBaseName + extension;

        try {
            Path uploadPath = Paths.get(System.getProperty("user.dir"), UPLOAD_DIR);
            Files.createDirectories(uploadPath);
            Path target = uploadPath.resolve(filename);
            file.transferTo(target.toFile());
            return filename;
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to store image. Please try again.");
        }
    }

    private void deletePreviousIfDifferent(String previousFileName, String newFileName) {
        if (previousFileName == null || previousFileName.isBlank() || previousFileName.equals(newFileName)) {
            return;
        }
        try {
            Path uploadPath = Paths.get(System.getProperty("user.dir"), UPLOAD_DIR);
            Files.deleteIfExists(uploadPath.resolve(previousFileName));
        } catch (IOException ignored) {
        }
    }
}
