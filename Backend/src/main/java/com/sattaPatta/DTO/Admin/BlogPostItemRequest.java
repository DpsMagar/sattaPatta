package com.sattaPatta.DTO.Admin;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BlogPostItemRequest {

    private Long id;

    @NotBlank(message = "Blog title is required")
    private String title;

    @NotBlank(message = "Blog excerpt is required")
    private String excerpt;

    @NotBlank(message = "Blog category is required")
    private String category;

    @NotBlank(message = "Blog author is required")
    private String author;

    @NotBlank(message = "Publish date is required")
    private String publishDate;

    @NotBlank(message = "Comments label is required")
    private String commentsLabel;

    @NotBlank(message = "Detail paragraph one is required")
    private String detailParagraphOne;

    @NotBlank(message = "Detail quote is required")
    private String detailQuote;

    @NotBlank(message = "Detail paragraph two is required")
    private String detailParagraphTwo;

    @NotBlank(message = "Detail paragraph three is required")
    private String detailParagraphThree;

    @NotBlank(message = "Tags are required")
    private String tags;
}
