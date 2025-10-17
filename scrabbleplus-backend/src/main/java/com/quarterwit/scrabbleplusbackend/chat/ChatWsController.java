package com.quarterwit.scrabbleplusbackend.chat;

import com.quarterwit.scrabbleplusbackend.chat.dto.ChatMessageDTO;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.util.MimeTypeUtils;

@Controller
public class ChatWsController {
    private final ChatService chatService;
    private final SimpMessagingTemplate template;

    public ChatWsController(ChatService chatService, SimpMessagingTemplate template) {
        this.chatService = chatService;
        this.template = template;
    }

    // client SEND: /app/chat/global/send
    // server BROADCAST: /topic/chat/global
    @MessageMapping("/chat/global/send")
    public void handle(ChatMessageDTO incoming) {
        var saved = chatService.saveIncoming(incoming);

        var headers = org.springframework.messaging.simp.SimpMessageHeaderAccessor.create();
        headers.setContentType(org.springframework.util.MimeTypeUtils.APPLICATION_JSON); // <-- critical
        template.convertAndSend("/topic/chat/global", saved, headers.getMessageHeaders());
    }

}
