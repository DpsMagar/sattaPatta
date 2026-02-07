package com.sattaPatta.DTO.Admin;

import com.sattaPatta.Enums.PaymentMethod;
import com.sattaPatta.Enums.TransactionStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrdersListingDTO {
    private String buyer;
    private String seller;
    private String type;
    private Integer amount;
    private PaymentMethod payment;
    private TransactionStatus paymentStatus;
    private String orderStatus;
    private LocalDateTime orderedAt;
}
