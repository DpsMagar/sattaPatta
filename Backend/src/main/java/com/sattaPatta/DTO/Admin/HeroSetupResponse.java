package com.sattaPatta.DTO.Admin;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class HeroSetupResponse {
    private String landingImageOne;
    private String landingImageTwo;
    private String landingHeadingOne;
    private String landingSubHeadingOne;
    private String landingHeadingTwo;
    private String landingSubHeadingTwo;
}
