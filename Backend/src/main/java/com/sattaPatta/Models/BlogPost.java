package com.sattaPatta.Models;

import com.sattaPatta.DTO.Admin.BlogPostItemResponse;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@SqlResultSetMapping(
        name = "BlogPostItemResponseMapping",
        classes = @ConstructorResult(
                targetClass = BlogPostItemResponse.class,
                columns = {
                        @ColumnResult(name = "id", type = Long.class),
                        @ColumnResult(name = "title", type = String.class),
                        @ColumnResult(name = "excerpt", type = String.class),
                        @ColumnResult(name = "category", type = String.class),
                        @ColumnResult(name = "author", type = String.class),
                        @ColumnResult(name = "publishDate", type = String.class),
                        @ColumnResult(name = "commentsLabel", type = String.class),
                        @ColumnResult(name = "image", type = String.class),
                        @ColumnResult(name = "detailParagraphOne", type = String.class),
                        @ColumnResult(name = "detailQuote", type = String.class),
                        @ColumnResult(name = "detailParagraphTwo", type = String.class),
                        @ColumnResult(name = "detailParagraphThree", type = String.class),
                        @ColumnResult(name = "tags", type = String.class),
                        @ColumnResult(name = "displayOrder", type = Integer.class)
                }
        )
)

@NamedNativeQuery(
        name = "BlogPost.loadAll",
        resultSetMapping = "BlogPostItemResponseMapping",
        query = """
            SELECT
                bp.id AS id,
                bp.title AS title,
                bp.excerpt AS excerpt,
                bp.category AS category,
                bp.author AS author,
                bp.publish_date AS publishDate,
                bp.comments_label AS commentsLabel,
                CASE
                    WHEN bp.image IS NULL OR bp.image = '' THEN '/images/blog-04.jpg'
                    WHEN bp.image LIKE '/images/%' OR bp.image LIKE 'http%' THEN bp.image
                    ELSE CONCAT('/images/uploads/', bp.image)
                END AS image,
                COALESCE(bp.detail_paragraph_one, '') AS detailParagraphOne,
                COALESCE(bp.detail_quote, '') AS detailQuote,
                COALESCE(bp.detail_paragraph_two, '') AS detailParagraphTwo,
                COALESCE(bp.detail_paragraph_three, '') AS detailParagraphThree,
                COALESCE(bp.tags, '') AS tags,
                bp.display_order AS displayOrder
            FROM blog_post bp
            ORDER BY bp.display_order ASC, bp.id ASC
        """
)

@Entity
@Table(name = "blog_post")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BlogPost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String title;

    @Lob
    @Column(nullable = false)
    private String excerpt;

    @Column(nullable = false, length = 120)
    private String category;

    @Column(nullable = false, length = 120)
    private String author;

    @Column(nullable = false, length = 80)
    private String publishDate;

    @Column(nullable = false, length = 80)
    private String commentsLabel;

    @Column(length = 255)
    private String image;

    @Lob
    private String detailParagraphOne;

    @Lob
    private String detailQuote;

    @Lob
    private String detailParagraphTwo;

    @Lob
    private String detailParagraphThree;

    @Lob
    private String tags;

    @Column(nullable = false)
    private Integer displayOrder;
}