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

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class BlogPostService {

    private static final String DEFAULT_BLOG_IMAGE = "/images/blog-04.jpg";

    private final BlogPostRepository blogPostRepository;
    private final EntityManager entityManager;
    private final ImageStorageService imageStorageService;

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

        String filename = imageStorageService.storeImage(image, "blog/posts/" + postId, "image");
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
                .getResultList()
                .stream()
                .map(this::withResolvedImage)
                .toList();
    }

    private void deleteImageIfPresent(String image) {
        imageStorageService.deleteObjectIfManaged(image);
    }

    private BlogPostItemResponse withResolvedImage(BlogPostItemResponse post) {
        post.setImage(imageStorageService.resolveImageUrl(post.getImage(), DEFAULT_BLOG_IMAGE));
        return post;
    }
}
