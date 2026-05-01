package com.sattaPatta.DTO.Customer;

import com.sattaPatta.Enums.PromoCodeType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromoPublicCardDto {
    private Long id;
    private String code;
    private String title;
    private String description;
    private String image;
    private PromoCodeType promoType;
    private Integer tokenValue;
    private Integer freeListingCount;
    private Integer remainingQuantity;
    private LocalDateTime validUntil;
}
