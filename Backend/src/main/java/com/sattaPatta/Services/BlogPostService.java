package com.sattaPatta.Services;

import com.sattaPatta.DTO.Admin.BlogPostItemRequest;
import com.sattaPatta.DTO.Admin.BlogPostItemResponse;
import com.sattaPatta.DTO.Admin.BlogPostsResponse;
import com.sattaPatta.DTO.Admin.SaveBlogPostsRequest;
import com.sattaPatta.Models.BlogPost;
import com.sattaPatta.Repositories.BlogPostRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class BlogPostService {

    private static final String UPLOAD_DIR = "src/main/resources/static/images/uploads";

    private final BlogPostRepository blogPostRepository;
    private final EntityManager entityManager;

    @Transactional(readOnly = true)
    public BlogPostsResponse getBlogPosts() {
        return BlogPostsResponse.builder()
                .posts(loadBlogPosts())
                .build();
    }

    @Transactional
    public BlogPostsResponse saveBlogPosts(SaveBlogPostsRequest request) {
        List<BlogPost> existingPosts = blogPostRepository.findAll();
        Map<Long, BlogPost> existingById = new HashMap<>();
        for (BlogPost post : existingPosts) {
            existingById.put(post.getId(), post);
        }

        Set<Long> requestedIds = request.getPosts().stream()
                .map(BlogPostItemRequest::getId)
                .filter(id -> id != null)
                .collect(java.util.stream.Collectors.toSet());

        for (BlogPost existingPost : existingPosts) {
            if (!requestedIds.contains(existingPost.getId())) {
                deleteImageIfPresent(existingPost.getImage());
                blogPostRepository.delete(existingPost);
            }
        }

        for (int index = 0; index < request.getPosts().size(); index++) {
            BlogPostItemRequest item = request.getPosts().get(index);
            BlogPost blogPost = item.getId() == null ? new BlogPost() : existingById.getOrDefault(item.getId(), new BlogPost());
            blogPost.setTitle(item.getTitle());
            blogPost.setExcerpt(item.getExcerpt());
            blogPost.setCategory(item.getCategory());
            blogPost.setAuthor(item.getAuthor());
            blogPost.setPublishDate(item.getPublishDate());
            blogPost.setCommentsLabel(item.getCommentsLabel());
            blogPost.setDetailParagraphOne(item.getDetailParagraphOne());
            blogPost.setDetailQuote(item.getDetailQuote());
            blogPost.setDetailParagraphTwo(item.getDetailParagraphTwo());
            blogPost.setDetailParagraphThree(item.getDetailParagraphThree());
            blogPost.setTags(item.getTags());
            blogPost.setDisplayOrder(index);
            blogPostRepository.save(blogPost);
        }

        entityManager.flush();
        return getBlogPosts();
    }

    @Transactional
    public BlogPostsResponse updateBlogImage(Long postId, MultipartFile image) {
        BlogPost blogPost = blogPostRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Blog post not found"));

        String filename = storeImage(image, "BlogPost" + postId);
        if (filename == null) {
            throw new IllegalArgumentException("Image is required");
        }

        deleteImageIfPresent(blogPost.getImage());
        blogPost.setImage(filename);
        blogPostRepository.save(blogPost);
        entityManager.flush();
        return getBlogPosts();
    }

    @Transactional(readOnly = true)
    public List<BlogPostItemResponse> loadBlogPosts() {
        return entityManager.createNamedQuery("BlogPost.loadAll", BlogPostItemResponse.class)
                .getResultList();
    }

    private String storeImage(MultipartFile file, String preferredBaseName) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.toLowerCase(Locale.ENGLISH).startsWith("image/")) {
            throw new IllegalArgumentException("Only image uploads are allowed");
        }

        String extension = "";
        String originalName = file.getOriginalFilename();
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

    private void deleteImageIfPresent(String image) {
        if (image == null || image.isBlank() || image.startsWith("/images/") || image.startsWith("http://") || image.startsWith("https://")) {
            return;
        }
        try {
            Path uploadPath = Paths.get(System.getProperty("user.dir"), UPLOAD_DIR);
            Files.deleteIfExists(uploadPath.resolve(image));
        } catch (IOException ignored) {
        }
    }
}
