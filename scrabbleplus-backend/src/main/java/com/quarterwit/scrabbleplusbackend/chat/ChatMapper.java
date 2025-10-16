// src/main/java/com/quarterwit/scrabbleplusbackend/chat/ChatMapper.java
package com.quarterwit.scrabbleplusbackend.chat;

import com.quarterwit.scrabbleplusbackend.chat.dto.ChatMessageDTO;
import com.quarterwit.scrabbleplusbackend.chat.entity.ChatMessage;
import org.mapstruct.*;

import java.time.*;

@Mapper(componentModel = "spring")
public interface ChatMapper {
    @Mapping(target = "sender",   source = "author")
    @Mapping(target = "content",  source = "text")
    @Mapping(target = "timestamp", expression = "java(toLdt(e.getTimestamp()))")
    ChatMessageDTO toDto(ChatMessage e);

    // helper
    default LocalDateTime toLdt(long epochMs) {
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMs), ZoneId.systemDefault());
    }
}
