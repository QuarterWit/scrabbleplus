package com.quarterwit.scrabbleplusbackend.player;

import com.quarterwit.scrabbleplusbackend.player.entity.Player;
import com.quarterwit.scrabbleplusbackend.player.dto.PlayerDTO;
import com.quarterwit.scrabbleplusbackend.player.PlayerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * ✅ Full-slice integration test:
 * Controller → Service → Repository → H2 + Flyway
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional // rollback DB after each test
class PlayerSliceTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private PlayerRepository repo;

    private Long testId;

    @BeforeEach
    void setup() {
        repo.deleteAll();
        Player p = new Player();
        p.setUsername("mohib");
        // leave other fields null → @PrePersist and DB defaults take over
        p = repo.save(p);
        testId = p.getId();
    }


    @Test
    void getPlayerById_returnsValidDto() throws Exception {
        mvc.perform(get("/api/players/{id}", testId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testId))
                .andExpect(jsonPath("$.username").value("mohib"))
                .andExpect(jsonPath("$.score").value(0))
                .andExpect(jsonPath("$.rating").value(1200));
    }

    @Test
    void repoPersistsPlayer() {
        var all = repo.findAll();
        assertThat(all).hasSize(1);
        assertThat(all.get(0).getUsername()).isEqualTo("mohib");
    }
}
