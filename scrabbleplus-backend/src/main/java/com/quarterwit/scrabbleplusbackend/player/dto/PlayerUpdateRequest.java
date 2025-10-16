package com.quarterwit.scrabbleplusbackend.player.dto;

/**
 * Used when updating an existing player's data.
 */
// PlayerUpdateRequest (patch-like)
public record PlayerUpdateRequest(
        Integer score, Boolean online, String rank, Integer games, Integer wins, Integer rating
) { }