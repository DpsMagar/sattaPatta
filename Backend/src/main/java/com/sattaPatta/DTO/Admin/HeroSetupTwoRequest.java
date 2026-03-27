package com.sattaPatta.DTO.Admin;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class HeroSetupTwoRequest {

    @Valid
    @NotEmpty
    @Size(min = 3, max = 3)
    private List<HeroSetupTwoItemRequest> items;
}
