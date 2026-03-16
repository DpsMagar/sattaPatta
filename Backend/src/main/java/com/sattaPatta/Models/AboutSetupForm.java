package com.sattaPatta.Models;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AboutSetupForm {

    private String storyTitle;
    private String storyParagraphOne;
    private String storyParagraphTwo;
    private String storyParagraphThree;
    private String missionTitle;
    private String missionParagraph;
    private String missionQuote;
    private String missionQuoteAuthor;
}
