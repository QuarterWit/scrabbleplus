// src/main/java/.../chat/EchoWsController.java
package com.quarterwit.scrabbleplusbackend.chat;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
public class EchoWsController {
    @MessageMapping("/echo")              // client SEND → /app/echo
    @SendTo("/topic/echo")                // broker BROADCAST → /topic/echo
    public String echo(String payload) {  // simple String (no JSON)
        return "echo:" + payload;
    }
}
