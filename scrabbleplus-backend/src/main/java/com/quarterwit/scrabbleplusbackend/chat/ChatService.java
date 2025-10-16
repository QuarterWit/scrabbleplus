package com.quarterwit.scrabbleplusbackend.chat;

import com.quarterwit.scrabbleplusbackend.chat.entity.ChatMessage; // ✅
import com.quarterwit.scrabbleplusbackend.chat.dto.*;              // ✅
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import java.time.*;                                                // ✅

@Service
public class ChatService {
    private final ChatMessageRepository repo;
    private final ChatMapper mapper; // ✅ new

    public ChatService(ChatMessageRepository repo, ChatMapper mapper) {
        this.repo = repo; this.mapper = mapper;
    }

    public ChatMessageDTO saveIncoming(ChatMessageDTO dto) { // ✅ accept DTO
        var saved = repo.save(ChatMessage.builder()
                .author(dto.sender() == null ? "Unknown" : dto.sender().trim())
                .text(dto.content() == null ? "" : dto.content().trim())
                .timestamp(System.currentTimeMillis())
                .build());
        return mapper.toDto(saved);
    }

    public ChatDTO recent(int limit) {
        var list = repo.findRecent(PageRequest.of(0, Math.max(1, Math.min(limit, 200))));
        var dtos = list.stream().map(mapper::toDto).toList();
        return new ChatDTO(dtos.reversed(), list.size());
    }
}
