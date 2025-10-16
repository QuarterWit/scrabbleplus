package com.quarterwit.scrabbleplusbackend.player.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Entity
@Table(name = "player")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Player {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    // keep boxed to let DB defaults apply
    private Integer score;                // default 0
    private Boolean online;               // default false

    @Column(name = "last_seen_at", nullable = false)
    private java.time.Instant lastSeenAt; // default now()

    @Column(nullable = false)
    private String rank;                  // default 'Bronze'

    private Integer games;                // default 0
    private Integer wins;                 // default 0
    private Integer rating;               // default 1200

    @PrePersist
    void prePersist() {
        if (score == null)     score = 0;
        if (online == null)    online = false;
        if (lastSeenAt == null) lastSeenAt = java.time.Instant.now();
        if (rank == null)      rank = "Bronze";
        if (games == null)     games = 0;
        if (wins == null)      wins = 0;
        if (rating == null)    rating = 1200;
    }


}
