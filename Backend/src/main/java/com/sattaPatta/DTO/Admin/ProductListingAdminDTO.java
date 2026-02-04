package com.sattaPatta.DTO.Admin;

import com.sattaPatta.Enums.ItemStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ProductListingAdminDTO {
    private Long orderId;
    private String title;
    private String category;
    private String sellerName;
    private String type;
    private Integer price;
    private ItemStatus status;
    private LocalDateTime createdAt;
}
