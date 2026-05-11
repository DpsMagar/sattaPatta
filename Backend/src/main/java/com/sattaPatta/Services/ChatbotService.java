package com.sattaPatta.Services;

import com.sattaPatta.DTO.Customer.ChatbotInterpreterResult;
import com.sattaPatta.DTO.Customer.ChatbotMessageResponse;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ChatbotService {

    private final HuggingFaceInterpreterService huggingFaceInterpreterService;
    private final ChatbotActionService chatbotActionService;

    public ChatbotMessageResponse respond(String message) {
        ChatbotInterpreterResult interpreted = huggingFaceInterpreterService.interpret(message);
        ChatbotMessageResponse response = chatbotActionService.handle(message, interpreted);
        log.info("Chatbot question='{}' intent='{}' answer='{}'",
                summarize(message),
                interpreted.getIntent(),
                summarize(response.getReply()));
        return response;
    }

    private String summarize(String value) {
        if (value == null || value.isBlank()) {
            return "<empty>";
        }
        return value.length() <= 300 ? value : value.substring(0, 300) + "...";
    }
}
