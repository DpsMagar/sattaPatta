package com.sattaPatta.DTO.Customer;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChatbotMessageRequest {

    @NotBlank
    private String message;

    private String sessionId;
}
