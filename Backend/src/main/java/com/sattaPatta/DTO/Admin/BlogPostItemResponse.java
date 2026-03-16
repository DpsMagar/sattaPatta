package com.sattaPatta.DTO.Admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlogPostItemResponse {

    private Long id;
    private String title;
    private String excerpt;
    private String category;
    private String author;
    private String publishDate;
    private String commentsLabel;
    private String image;
    private String detailParagraphOne;
    private String detailQuote;
    private String detailParagraphTwo;
    private String detailParagraphThree;
    private String tags;
    private Integer displayOrder;
}
