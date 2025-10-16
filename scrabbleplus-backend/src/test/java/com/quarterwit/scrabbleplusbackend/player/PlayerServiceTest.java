package com.quarterwit.scrabbleplusbackend.player;

import com.quarterwit.scrabbleplusbackend.player.dto.PlayerCreateRequest;
import com.quarterwit.scrabbleplusbackend.player.dto.PlayerDTO;
import com.quarterwit.scrabbleplusbackend.player.entity.Player;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class PlayerServiceTest {

    @Test
    void findById_mapsEntityToDto() {
        PlayerRepository repo = mock(PlayerRepository.class);
        PlayerMapper mapper = mock(PlayerMapper.class);
        PlayerService service = new PlayerService(repo, mapper);

        Long id = 1L;

        Player p = new Player();
        p.setId(id);
        p.setUsername("alice");
        p.setScore(0);

        when(repo.findById(id)).thenReturn(Optional.of(p));

        var dto = new PlayerDTO(
                id, "alice", 0, false,
                Instant.parse("2025-01-01T00:00:00Z"),
                "Bronze", 0, 0, 1200
        );
        when(mapper.toDTO(p)).thenReturn(dto);

        PlayerDTO out = service.findById(id);

        assertThat(out.id()).isEqualTo(id);
        assertThat(out.username()).isEqualTo("alice");
        verify(repo).findById(id);
        verify(mapper).toDTO(p);
    }

    @Test
    void create_savesMappedEntity_andReturnsId() {
        PlayerRepository repo = mock(PlayerRepository.class);
        PlayerMapper mapper = mock(PlayerMapper.class);
        PlayerService service = new PlayerService(repo, mapper);

        var req = new PlayerCreateRequest("bob");

        // mapper.toEntity maps request → new entity with username
        Player toSave = new Player();
        toSave.setUsername("bob");
        when(mapper.toEntity(req)).thenReturn(toSave);

        // repo.save assigns id (simulate DB)
        when(repo.save(any(Player.class))).thenAnswer(inv -> {
            Player saved = inv.getArgument(0);
            saved.setId(42L);
            // simulate defaults filled
            saved.setScore(saved.getScore() == null ? 0 : saved.getScore());
            saved.setOnline(saved.getOnline() == null ? false : saved.getOnline());
            saved.setLastSeenAt(saved.getLastSeenAt() == null ? Instant.parse("2025-01-01T00:00:00Z") : saved.getLastSeenAt());
            saved.setRank(saved.getRank() == null ? "Bronze" : saved.getRank());
            saved.setGames(saved.getGames() == null ? 0 : saved.getGames());
            saved.setWins(saved.getWins() == null ? 0 : saved.getWins());
            saved.setRating(saved.getRating() == null ? 1200 : saved.getRating());
            return saved;
        });

        // mapper.toDTO on the saved entity
        when(mapper.toDTO(any(Player.class))).thenAnswer(inv -> {
            Player s = inv.getArgument(0);
            return new PlayerDTO(
                    s.getId(), s.getUsername(),
                    s.getScore() == null ? 0 : s.getScore(),
                    s.getOnline() != null && s.getOnline(),
                    s.getLastSeenAt(),
                    s.getRank(), s.getGames(), s.getWins(), s.getRating()
            );
        });

        PlayerDTO dto = service.create(req);

        assertThat(dto.id()).isEqualTo(42L);
        assertThat(dto.username()).isEqualTo("bob");

        verify(mapper).toEntity(req);
        verify(repo).save(any(Player.class));
        verify(mapper).toDTO(any(Player.class));
    }
}
