package com.sattaPatta.DTO.Admin;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AddBlogSetupRequest {

    @NotBlank
    private String blogPostOneTitle;

    @NotBlank
    private String blogPostOneExcerpt;

    @NotBlank
    private String blogPostOneCategory;

    @NotBlank
    private String blogPostOneAuthor;

    @NotBlank
    private String blogPostOneDate;

    @NotBlank
    private String blogPostOneComments;

    @NotBlank
    private String blogPostTwoTitle;

    @NotBlank
    private String blogPostTwoExcerpt;

    @NotBlank
    private String blogPostTwoCategory;

    @NotBlank
    private String blogPostTwoAuthor;

    @NotBlank
    private String blogPostTwoDate;

    @NotBlank
    private String blogPostTwoComments;

    @NotBlank
    private String blogPostThreeTitle;

    @NotBlank
    private String blogPostThreeExcerpt;

    @NotBlank
    private String blogPostThreeCategory;

    @NotBlank
    private String blogPostThreeAuthor;

    @NotBlank
    private String blogPostThreeDate;

    @NotBlank
    private String blogPostThreeComments;

    @NotBlank
    private String blogCategories;

    @NotBlank
    private String blogTags;
}
