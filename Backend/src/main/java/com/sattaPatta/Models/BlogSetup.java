package com.sattaPatta.Models;

import com.sattaPatta.DTO.Admin.BlogSetupResponse;
import jakarta.persistence.Column;
import jakarta.persistence.ColumnResult;
import jakarta.persistence.ConstructorResult;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.NamedNativeQuery;
import jakarta.persistence.SqlResultSetMapping;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@SqlResultSetMapping(
        name = "BlogSetupResponseMapping",
        classes = @ConstructorResult(
                targetClass = BlogSetupResponse.class,
                columns = {
                        @ColumnResult(name = "blogPostOneTitle", type = String.class),
                        @ColumnResult(name = "blogPostOneExcerpt", type = String.class),
                        @ColumnResult(name = "blogPostOneCategory", type = String.class),
                        @ColumnResult(name = "blogPostOneAuthor", type = String.class),
                        @ColumnResult(name = "blogPostOneDate", type = String.class),
                        @ColumnResult(name = "blogPostOneComments", type = String.class),
                        @ColumnResult(name = "blogPostOneImage", type = String.class),
                        @ColumnResult(name = "blogPostTwoTitle", type = String.class),
                        @ColumnResult(name = "blogPostTwoExcerpt", type = String.class),
                        @ColumnResult(name = "blogPostTwoCategory", type = String.class),
                        @ColumnResult(name = "blogPostTwoAuthor", type = String.class),
                        @ColumnResult(name = "blogPostTwoDate", type = String.class),
                        @ColumnResult(name = "blogPostTwoComments", type = String.class),
                        @ColumnResult(name = "blogPostTwoImage", type = String.class),
                        @ColumnResult(name = "blogPostThreeTitle", type = String.class),
                        @ColumnResult(name = "blogPostThreeExcerpt", type = String.class),
                        @ColumnResult(name = "blogPostThreeCategory", type = String.class),
                        @ColumnResult(name = "blogPostThreeAuthor", type = String.class),
                        @ColumnResult(name = "blogPostThreeDate", type = String.class),
                        @ColumnResult(name = "blogPostThreeComments", type = String.class),
                        @ColumnResult(name = "blogPostThreeImage", type = String.class),
                        @ColumnResult(name = "blogCategories", type = String.class),
                        @ColumnResult(name = "blogTags", type = String.class)
                }
        )
)
@NamedNativeQuery(
        name = "BlogSetup.loadBlogSetup",
        resultSetMapping = "BlogSetupResponseMapping",
        query = """
            SELECT
                bs.blog_post_one_title AS blogPostOneTitle,
                bs.blog_post_one_excerpt AS blogPostOneExcerpt,
                bs.blog_post_one_category AS blogPostOneCategory,
                bs.blog_post_one_author AS blogPostOneAuthor,
                bs.blog_post_one_date AS blogPostOneDate,
                bs.blog_post_one_comments AS blogPostOneComments,
                CASE
                    WHEN bs.blog_post_one_image IS NULL OR bs.blog_post_one_image = '' THEN '/images/blog-04.jpg'
                    WHEN bs.blog_post_one_image LIKE '/images/%' OR bs.blog_post_one_image LIKE 'http%' THEN bs.blog_post_one_image
                    ELSE CONCAT('/images/uploads/', bs.blog_post_one_image)
                END AS blogPostOneImage,
                bs.blog_post_two_title AS blogPostTwoTitle,
                bs.blog_post_two_excerpt AS blogPostTwoExcerpt,
                bs.blog_post_two_category AS blogPostTwoCategory,
                bs.blog_post_two_author AS blogPostTwoAuthor,
                bs.blog_post_two_date AS blogPostTwoDate,
                bs.blog_post_two_comments AS blogPostTwoComments,
                CASE
                    WHEN bs.blog_post_two_image IS NULL OR bs.blog_post_two_image = '' THEN '/images/blog-05.jpg'
                    WHEN bs.blog_post_two_image LIKE '/images/%' OR bs.blog_post_two_image LIKE 'http%' THEN bs.blog_post_two_image
                    ELSE CONCAT('/images/uploads/', bs.blog_post_two_image)
                END AS blogPostTwoImage,
                bs.blog_post_three_title AS blogPostThreeTitle,
                bs.blog_post_three_excerpt AS blogPostThreeExcerpt,
                bs.blog_post_three_category AS blogPostThreeCategory,
                bs.blog_post_three_author AS blogPostThreeAuthor,
                bs.blog_post_three_date AS blogPostThreeDate,
                bs.blog_post_three_comments AS blogPostThreeComments,
                CASE
                    WHEN bs.blog_post_three_image IS NULL OR bs.blog_post_three_image = '' THEN '/images/blog-06.jpg'
                    WHEN bs.blog_post_three_image LIKE '/images/%' OR bs.blog_post_three_image LIKE 'http%' THEN bs.blog_post_three_image
                    ELSE CONCAT('/images/uploads/', bs.blog_post_three_image)
                END AS blogPostThreeImage,
                bs.blog_categories AS blogCategories,
                bs.blog_tags AS blogTags
            FROM blog_setup bs
            ORDER BY bs.id ASC
            LIMIT 1
        """
)
@Entity
@Table(name = "blog_setup")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BlogSetup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String blogPostOneTitle;

    @Column(nullable = false, length = 1200)
    private String blogPostOneExcerpt;

    @Column(nullable = false, length = 120)
    private String blogPostOneCategory;

    @Column(nullable = false, length = 120)
    private String blogPostOneAuthor;

    @Column(nullable = false, length = 80)
    private String blogPostOneDate;

    @Column(nullable = false, length = 80)
    private String blogPostOneComments;

    private String blogPostOneImage;

    @Column(nullable = false, length = 255)
    private String blogPostTwoTitle;

    @Column(nullable = false, length = 1200)
    private String blogPostTwoExcerpt;

    @Column(nullable = false, length = 120)
    private String blogPostTwoCategory;

    @Column(nullable = false, length = 120)
    private String blogPostTwoAuthor;

    @Column(nullable = false, length = 80)
    private String blogPostTwoDate;

    @Column(nullable = false, length = 80)
    private String blogPostTwoComments;

    private String blogPostTwoImage;

    @Column(nullable = false, length = 255)
    private String blogPostThreeTitle;

    @Column(nullable = false, length = 1200)
    private String blogPostThreeExcerpt;

    @Column(nullable = false, length = 120)
    private String blogPostThreeCategory;

    @Column(nullable = false, length = 120)
    private String blogPostThreeAuthor;

    @Column(nullable = false, length = 80)
    private String blogPostThreeDate;

    @Column(nullable = false, length = 80)
    private String blogPostThreeComments;

    private String blogPostThreeImage;

    @Column(nullable = false, length = 1000)
    private String blogCategories;

    @Column(nullable = false, length = 1000)
    private String blogTags;
}
