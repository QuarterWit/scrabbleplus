package com.quarterwit.scrabbleplusbackend.chat;

import com.quarterwit.scrabbleplusbackend.chat.dto.ChatDTO; // ✅
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatRestController {
    private final ChatService chatService;
    public ChatRestController(ChatService chatService) { this.chatService = chatService; }

    @GetMapping("/history")
    public ChatDTO history(@RequestParam(defaultValue = "50") int limit) { // ✅ DTO
        return chatService.recent(limit);
    }
}
