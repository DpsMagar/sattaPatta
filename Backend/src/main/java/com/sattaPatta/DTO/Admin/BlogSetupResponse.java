package com.sattaPatta.DTO.Admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlogSetupResponse {

    private String blogPostOneTitle;
    private String blogPostOneExcerpt;
    private String blogPostOneCategory;
    private String blogPostOneAuthor;
    private String blogPostOneDate;
    private String blogPostOneComments;
    private String blogPostOneImage;

    private String blogPostTwoTitle;
    private String blogPostTwoExcerpt;
    private String blogPostTwoCategory;
    private String blogPostTwoAuthor;
    private String blogPostTwoDate;
    private String blogPostTwoComments;
    private String blogPostTwoImage;

    private String blogPostThreeTitle;
    private String blogPostThreeExcerpt;
    private String blogPostThreeCategory;
    private String blogPostThreeAuthor;
    private String blogPostThreeDate;
    private String blogPostThreeComments;
    private String blogPostThreeImage;

    private String blogCategories;
    private String blogTags;
}
