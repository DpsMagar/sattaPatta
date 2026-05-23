package com.sattaPatta.DTO.Admin;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class AboutSetupRequest {

    @NotBlank(message = "Story title is required")
    private String storyTitle;

    @NotBlank(message = "Story paragraph one is required")
    private String storyParagraphOne;

    @NotBlank(message = "Story paragraph two is required")
    private String storyParagraphTwo;

    @NotBlank(message = "Story paragraph three is required")
    private String storyParagraphThree;

    @NotBlank(message = "Mission title is required")
    private String missionTitle;

    @NotBlank(message = "Mission paragraph is required")
    private String missionParagraph;

    @NotBlank(message = "Mission quote is required")
    private String missionQuote;

    @NotBlank(message = "Mission quote author is required")
    private String missionQuoteAuthor;

    private MultipartFile storyImage;
    private MultipartFile missionImage;
}
