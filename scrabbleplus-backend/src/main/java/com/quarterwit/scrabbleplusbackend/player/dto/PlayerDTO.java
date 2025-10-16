package com.quarterwit.scrabbleplusbackend.player.dto;

/**
 * Standard response DTO for returning player info.
 */
public record PlayerDTO(
        Long id, String username, int score, boolean online,
        java.time.Instant lastSeenAt, String rank, int games, int wins, int rating
) { }

//public final class PlayerDTO {
//    private final Long id;
//    private final String username;
//    private final int score;
//
//    public PlayerDTO(Long id, String username, int score) { ... }
//    public Long id() { return id; }
//    public String username() { return username; }
//    public int score() { return score; }
//    // plus equals(), hashCode(), toString()
//}
