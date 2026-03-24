package com.sattaPatta.DTO.Admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminTokenReportResponse {
    private Long id;
    private String buyer;
    private Integer totalAmount;
    private Integer tokenCount;
    private String paymentMethod;
    private String paymentStatus;
    private LocalDateTime orderedAt;
}
