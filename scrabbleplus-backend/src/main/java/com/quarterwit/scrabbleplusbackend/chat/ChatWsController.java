package com.quarterwit.scrabbleplusbackend.chat;

import com.quarterwit.scrabbleplusbackend.chat.dto.ChatMessageDTO; // ✅
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
public class ChatWsController {
    private final ChatService chatService;
    public ChatWsController(ChatService chatService) { this.chatService = chatService; }

    // client SEND: /app/chat/global/send
    // server BROADCAST: /topic/chat/global
    @MessageMapping("/chat/global/send")
    @SendTo("/topic/chat/global")
    public ChatMessageDTO handle(ChatMessageDTO incoming) { // ✅ DTO in/out
        return chatService.saveIncoming(incoming);
    }
}
