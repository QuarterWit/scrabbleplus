package com.quarterwit.scrabbleplusbackend.shared.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void registerStompEndpoints(StompEndpointRegistry reg) {
        // STOMP handshake endpoint → ws://host/ws  (HTTP fallback: /ws/info for SockJS if you add .withSockJS())
        reg.addEndpoint("/ws")
                .setAllowedOriginPatterns("*"); // dev-friendly; tighten later
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry r) {
        // client SEND to /app/...
        r.setApplicationDestinationPrefixes("/app");
        // server BROADCAST to subscribers of /topic/...
        r.enableSimpleBroker("/topic");
    }
}
