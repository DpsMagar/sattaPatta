package com.sattaPatta.DTO.Admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AboutSetupResponse {

    private String storyTitle;
    private String storyParagraphOne;
    private String storyParagraphTwo;
    private String storyParagraphThree;
    private String storyImage;
    private String missionTitle;
    private String missionParagraph;
    private String missionQuote;
    private String missionQuoteAuthor;
    private String missionImage;
}
