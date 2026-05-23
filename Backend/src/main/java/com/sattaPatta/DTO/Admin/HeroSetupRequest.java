package com.sattaPatta.DTO.Admin;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class HeroSetupRequest {

    @NotBlank(message = "First hero heading is required")
    private String landingHeadingOne;

    @NotBlank(message = "First hero subheading is required")
    private String landingSubHeadingOne;

    @NotBlank(message = "Second hero heading is required")
    private String landingHeadingTwo;

    @NotBlank(message = "Second hero subheading is required")
    private String landingSubHeadingTwo;

    private MultipartFile landingImageOne;
    private MultipartFile landingImageTwo;
}
