package com.sattaPatta.DTO.Admin;

import com.sattaPatta.Enums.ItemGender;
import com.sattaPatta.Enums.ItemType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AdminCreateProductRequest {

    @NotBlank
    @Size(max = 120)
    private String name;

    @NotBlank
    private String category;

    @NotBlank
    @Size(max = 1000)
    private String description;

    @NotNull
    @Min(0)
    private Integer price;

    @Min(0)
    private Integer itemAge;

    @NotNull
    private ItemType listingType;

    private ItemGender gender;

    private String sellerPhone;
}

