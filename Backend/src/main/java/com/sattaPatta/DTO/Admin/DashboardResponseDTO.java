package com.sattaPatta.DTO.Admin;

import com.sattaPatta.Enums.TransactionStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DashboardResponseDTO {

    private Integer activeProductCount;
    private Integer listing;
    private Integer transaction;
    private Integer orders;
    List<Orders> ordersList;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Orders{

        private Integer orderId;
        private String ownerName;
        private String customerName;
        private Integer totalPrice;
        private TransactionStatus requested;

    }

}
