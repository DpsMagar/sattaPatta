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
public class AdminOrderResponse {
    private Long id;
    private String buyer;
    private String seller;
    private String listingType;
    private String itemTitle;
    private String primaryImage;
    private String secondaryImage;
    private Integer totalAmount;
    private String paymentMethod;
    private String paymentStatus;
    private String orderStatus;
    private String adminNotes;
    private String customerCancellationReason;
    private Boolean cancellationRequested;
    private Boolean cancellationApproved;
    private Boolean refundProcessed;
    private Integer refundAmount;
    private LocalDateTime orderedAt;
}

