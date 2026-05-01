package com.sattaPatta.DTO.Customer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromoDetailDto {
    private Long id;
    private String code;
    private String title;
    private String description;
    private String image;
    private Integer tokenValue;
    private Integer totalQuantity;
    private Integer collectedCount;
    private Integer remainingQuantity;
    private Integer perUserLimit;
    private Boolean active;
    private LocalDateTime validFrom;
    private LocalDateTime validUntil;
    private Boolean alreadyCollected;
    private Boolean collectible;
}
