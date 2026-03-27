package com.sattaPatta.DTO.Admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class HeroSetupTwoItemRequest {

    @NotNull
    private Long id;

    @NotNull
    private Integer displayOrder;

    @NotBlank
    private String header;

    @NotBlank
    private String subHeader;
}
