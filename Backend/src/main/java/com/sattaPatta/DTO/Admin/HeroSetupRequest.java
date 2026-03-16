package com.sattaPatta.DTO.Admin;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class HeroSetupRequest {

    @NotBlank
    private String landingHeadingOne;

    @NotBlank
    private String landingSubHeadingOne;

    @NotBlank
    private String landingHeadingTwo;

    @NotBlank
    private String landingSubHeadingTwo;

    private MultipartFile landingImageOne;
    private MultipartFile landingImageTwo;
}
