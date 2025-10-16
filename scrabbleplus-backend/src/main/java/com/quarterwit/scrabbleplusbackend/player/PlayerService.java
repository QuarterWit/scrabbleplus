package com.quarterwit.scrabbleplusbackend.player;
import com.quarterwit.scrabbleplusbackend.player.dto.*; import com.quarterwit.scrabbleplusbackend.player.entity.Player;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;

@Service
public class PlayerService {
    private final PlayerRepository repo;
    private final PlayerMapper mapper;

    public PlayerService(PlayerRepository repo, PlayerMapper mapper) {
        this.repo = repo; this.mapper = mapper;
    }

    @Transactional
    public PlayerDTO create(PlayerCreateRequest r) {
        Player p = mapper.toEntity(r);
        p = repo.save(p);
        return mapper.toDTO(p);
    }

    public PlayerDTO findById(Long id){
        return repo.findById(id).map(mapper::toDTO).orElseThrow();
    }
}
