package com.quarterwit.scrabbleplusbackend.chat.dto;

import java.util.List;

/**
 * Represents a chat snapshot, typically returned
 * when fetching message history via REST API.
 */
public record ChatDTO(
        List<ChatMessageDTO> messages,
        int totalCount
) { }
