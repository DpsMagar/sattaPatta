package com.sattaPatta.DTO.Admin;

import com.sattaPatta.Enums.PromoCodeType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@Data
public class AdminCreatePromoCodeRequest {

    @NotBlank
    @Size(max = 64)
    private String code;

    @NotBlank
    @Size(max = 120)
    private String title;

    @Size(max = 500)
    private String description;

    @NotNull
    private PromoCodeType promoType;

    @Min(1)
    private Integer tokenValue;

    @Min(1)
    private Integer freeListingCount;

    @Min(1)
    private Integer totalQuantity;

    @NotNull
    @Min(1)
    private Integer perUserLimit;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime validFrom;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime validUntil;

    private boolean active = true;

    private MultipartFile imageFile;
}
