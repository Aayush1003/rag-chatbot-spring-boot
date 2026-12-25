package com.aayush1003.ragchatbot.api;

import com.aayush1003.ragchatbot.chat.ChatService;
import com.aayush1003.ragchatbot.chat.ChatService.ChatResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        return chatService.answer(request.query(), request.topK() == null ? 4 : request.topK());
    }

    public record ChatRequest(
            @NotBlank String query,
            @Min(1) @Max(10) Integer topK
    ) {}
}
