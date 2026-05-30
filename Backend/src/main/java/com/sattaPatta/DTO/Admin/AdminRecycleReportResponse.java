package com.sattaPatta.DTO.Admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminRecycleReportResponse {
    private long totalRequests;
    private long requested;
    private long pickupPending;
    private long recyclingPending;
    private long completed;
    private long rejected;
    private long totalItems;
    private BigDecimal totalWeightKg;
    private long estimatedCredits;
    private List<AdminRecycleResponse> recentRecycling;
}
