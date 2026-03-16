package com.sattaPatta.DTO.Admin;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class AboutSetupRequest {

    @NotBlank
    private String storyTitle;

    @NotBlank
    private String storyParagraphOne;

    @NotBlank
    private String storyParagraphTwo;

    @NotBlank
    private String storyParagraphThree;

    @NotBlank
    private String missionTitle;

    @NotBlank
    private String missionParagraph;

    @NotBlank
    private String missionQuote;

    @NotBlank
    private String missionQuoteAuthor;

    private MultipartFile storyImage;
    private MultipartFile missionImage;
}
