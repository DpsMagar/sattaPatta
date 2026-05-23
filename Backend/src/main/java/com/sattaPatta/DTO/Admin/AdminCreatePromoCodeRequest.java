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

    @NotBlank(message = "Promo code is required")
    @Size(max = 64, message = "Promo code must be 64 characters or less")
    private String code;

    @NotBlank(message = "Promo title is required")
    @Size(max = 120, message = "Promo title must be 120 characters or less")
    private String title;

    @Size(max = 500, message = "Description must be 500 characters or less")
    private String description;

    @NotNull(message = "Promo type is required")
    private PromoCodeType promoType;

    @Min(value = 1, message = "Token value must be at least 1")
    private Integer tokenValue;

    @Min(value = 1, message = "Free listing count must be at least 1")
    private Integer freeListingCount;

    @Min(value = 1, message = "Total quantity must be at least 1")
    private Integer totalQuantity;

    @NotNull(message = "Per-user limit is required")
    @Min(value = 1, message = "Per-user limit must be at least 1")
    private Integer perUserLimit;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime validFrom;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime validUntil;

    private boolean active = true;

    private MultipartFile imageFile;
}
