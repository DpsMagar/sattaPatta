package com.sattaPatta.DTO.Customer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatbotMessageResponse {
    private String reply;
    private String intent;
    private List<ChatbotProductCardDto> products;
    private List<String> suggestions;
}
