package com.sattaPatta.DTO.Admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class HeroSetupTwoItemRequest {

    @NotNull(message = "Hero item id is required")
    private Long id;

    @NotNull(message = "Display order is required")
    private Integer displayOrder;

    @NotBlank(message = "Header is required")
    private String header;

    @NotBlank(message = "Subheader is required")
    private String subHeader;
}
