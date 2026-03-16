package com.sattaPatta.DTO.Admin;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class SaveBlogPostsRequest {

    @NotNull
    private List<@Valid BlogPostItemRequest> posts;
}
