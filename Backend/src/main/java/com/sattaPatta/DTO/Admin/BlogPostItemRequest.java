package com.sattaPatta.DTO.Admin;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BlogPostItemRequest {

    private Long id;

    @NotBlank
    private String title;

    @NotBlank
    private String excerpt;

    @NotBlank
    private String category;

    @NotBlank
    private String author;

    @NotBlank
    private String publishDate;

    @NotBlank
    private String commentsLabel;

    @NotBlank
    private String detailParagraphOne;

    @NotBlank
    private String detailQuote;

    @NotBlank
    private String detailParagraphTwo;

    @NotBlank
    private String detailParagraphThree;

    @NotBlank
    private String tags;
}
