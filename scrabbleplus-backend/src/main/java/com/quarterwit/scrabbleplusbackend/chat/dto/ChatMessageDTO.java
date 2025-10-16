package com.quarterwit.scrabbleplusbackend.chat.dto;

import java.time.LocalDateTime;

/**
 * Represents a single chat message sent in the lobby.
 * Used for WebSocket broadcasts and incremental updates.
 */
public record ChatMessageDTO(
        Long id,
        String sender,
        String content,
        LocalDateTime timestamp
) { }
