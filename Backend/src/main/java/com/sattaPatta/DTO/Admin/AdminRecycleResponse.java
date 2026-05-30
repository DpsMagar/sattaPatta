package com.sattaPatta.DTO.Admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminRecycleResponse {
    private Long id;
    private Long itemId;
    private String recyclerName;
    private String recyclerPhone;
    private String title;
    private String description;
    private String primaryImage;
    private String secondaryImage;
    private Integer itemCount;
    private BigDecimal approximateWeightKg;
    private String itemCondition;
    private String notes;
    private String adminNotes;
    private String status;
    private Integer creditsAwarded;
    private LocalDateTime requestedAt;
    private LocalDateTime updatedAt;
}
