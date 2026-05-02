package com.sattaPatta.DTO.Customer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatbotInterpreterResult {
    private String reply;
    private String intent;
    private String category;
    private String gender;
    private String priceTier;
    private Integer minPrice;
    private Integer maxPrice;
    private String sort;
    private String questionTopic;
    private Double confidence;
}
