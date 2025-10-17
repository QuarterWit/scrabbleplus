package com.quarterwit.scrabbleplusbackend.shared.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Native WS endpoint for STOMP clients
        registry.addEndpoint("/ws").setAllowedOriginPatterns("*");
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic");
        registry.setApplicationDestinationPrefixes("/app");
    }

    // ✅ This bean will be auto-detected and injected wherever needed (e.g., for STOMP converters)
    // WebSocketConfig
    @Bean
    public org.springframework.messaging.converter.MappingJackson2MessageConverter jacksonStompConverter(
            com.fasterxml.jackson.databind.ObjectMapper objectMapper) {
        var c = new org.springframework.messaging.converter.MappingJackson2MessageConverter();
        c.setObjectMapper(objectMapper); // has JavaTimeModule already
        return c;
    }

}
