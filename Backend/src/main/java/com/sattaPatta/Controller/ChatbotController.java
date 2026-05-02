package com.sattaPatta.Controller;

import com.sattaPatta.DTO.Customer.ChatbotMessageRequest;
import com.sattaPatta.DTO.Customer.ChatbotMessageResponse;
import com.sattaPatta.Services.ChatbotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ChatbotController {

    private final ChatbotService chatbotService;

    @PostMapping("/chatbot/message")
    public ResponseEntity<ChatbotMessageResponse> message(@Valid @RequestBody ChatbotMessageRequest request) {
        return ResponseEntity.ok(chatbotService.respond(request.getMessage()));
    }
}
