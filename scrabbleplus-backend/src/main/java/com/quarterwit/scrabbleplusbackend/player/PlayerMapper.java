package com.quarterwit.scrabbleplusbackend.player;

import com.quarterwit.scrabbleplusbackend.player.dto.PlayerCreateRequest;
import com.quarterwit.scrabbleplusbackend.player.dto.PlayerDTO;
import com.quarterwit.scrabbleplusbackend.player.dto.PlayerSummaryDTO;
import com.quarterwit.scrabbleplusbackend.player.dto.PlayerUpdateRequest;
import com.quarterwit.scrabbleplusbackend.player.entity.Player;
import org.mapstruct.*;
import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PlayerMapper {

    // ---- Entity -> DTOs ----
    PlayerDTO toDTO(Player player);
    PlayerSummaryDTO toSummaryDTO(Player player);

    @IterableMapping(elementTargetType = PlayerDTO.class)
    List<PlayerDTO> toDTOs(List<Player> players);

    @IterableMapping(elementTargetType = PlayerSummaryDTO.class)
    List<PlayerSummaryDTO> toSummaryDTOs(List<Player> players);

    // ---- Create DTO -> Entity ----
    // id is DB-generated; score will stay entity default (0) from your @Builder/@NoArgs
    @Mapping(target = "id", ignore = true)
    Player toEntity(PlayerCreateRequest request);

    // ---- Update (PATCH-like for score only) ----
    // Your request only has newScore, so map it explicitly.
    // PATCH-like update: only apply non-null fields from request
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "username", ignore = true),
            @Mapping(target = "lastSeenAt", ignore = true) // update elsewhere on activity/heartbeat
    })
    void updateEntity(@MappingTarget Player target, PlayerUpdateRequest request);


    // ---- Optional: DTO -> Entity merge (ignore id) ----
    @Mapping(target = "id", ignore = true)
    void mergeFromDTO(@MappingTarget Player target, PlayerDTO dto);
}
