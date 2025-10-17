package com.quarterwit.scrabbleplusbackend.chat;

import com.quarterwit.scrabbleplusbackend.chat.entity.ChatMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ChatSliceTest {

    @Autowired MockMvc mvc;
    @Autowired ChatMessageRepository repo;

    private long olderTs;
    private long newerTs;

    @BeforeEach
    void setup() {
        repo.deleteAll();

        olderTs = 1_700_000_000_000L; // older
        newerTs = olderTs + 60_000;   // newer by 1 minute

        // Seed two messages (required non-null columns: author, text, timestamp)
        repo.save(ChatMessage.builder()
                .author("alice")
                .text("hello")
                .timestamp(olderTs)
                .build());

        repo.save(ChatMessage.builder()
                .author("bob")
                .text("hi")
                .timestamp(newerTs)
                .build());
    }

    @Test
    void history_returnsChatDTO_withMessagesAndCount() throws Exception {
        // ChatService returns dtos.reversed(), so order becomes oldest → newest
        mvc.perform(get("/api/chat/history").param("limit", "50"))
                .andExpect(status().isOk())
                // top-level DTO fields
                .andExpect(jsonPath("$.totalCount").value(2))
                .andExpect(jsonPath("$.messages").isArray())
                .andExpect(jsonPath("$.messages.length()").value(2))
                // first item is the OLDER one (alice/hello)
                .andExpect(jsonPath("$.messages[0].sender").value("alice"))
                .andExpect(jsonPath("$.messages[0].content").value("hello"))
                .andExpect(jsonPath("$.messages[0].id").isNumber())
                .andExpect(jsonPath("$.messages[0].timestamp").isNotEmpty())
                // second item is the NEWER one (bob/hi)
                .andExpect(jsonPath("$.messages[1].sender").value("bob"))
                .andExpect(jsonPath("$.messages[1].content").value("hi"))
                .andExpect(jsonPath("$.messages[1].id").isNumber())
                .andExpect(jsonPath("$.messages[1].timestamp").isNotEmpty());
    }
}
