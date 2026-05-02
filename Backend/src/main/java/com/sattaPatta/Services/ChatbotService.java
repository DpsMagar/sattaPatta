package com.sattaPatta.Services;

import com.sattaPatta.DTO.Customer.ChatbotInterpreterResult;
import com.sattaPatta.DTO.Customer.ChatbotMessageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatbotService {

    private final HuggingFaceInterpreterService huggingFaceInterpreterService;
    private final ChatbotActionService chatbotActionService;

    public ChatbotMessageResponse respond(String message) {
        ChatbotInterpreterResult interpreted = huggingFaceInterpreterService.interpret(message);
        return chatbotActionService.handle(message, interpreted);
    }
}
