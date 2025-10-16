package com.quarterwit.scrabbleplusbackend.player;

import com.quarterwit.scrabbleplusbackend.player.dto.PlayerDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;

import java.time.Instant;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PlayerController.class)
class PlayerControllerWebMvcTest {

    @Autowired MockMvc mvc;

    @MockBean PlayerService playerService;

    @WithMockUser
    @Test
    void getById_returns200AndBody() throws Exception {
        var dto = new PlayerDTO(
                1L, "alice", 0, false,
                Instant.parse("2025-01-01T00:00:00Z"),
                "Bronze", 0, 0, 1200
        );
        when(playerService.findById(1L)).thenReturn(dto);

        mvc.perform(get("/api/players/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("alice"))
                .andExpect(jsonPath("$.score").value(0));
    }
}
