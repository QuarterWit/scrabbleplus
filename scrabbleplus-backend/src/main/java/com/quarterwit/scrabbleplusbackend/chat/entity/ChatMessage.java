package com.quarterwit.scrabbleplusbackend.chat.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "chat_message")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ChatMessage {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String author;

    @Column(nullable = false, length = 2000)
    private String text;

    // epoch millis; easier for FE to sort without TZ headaches
    @Column(nullable = false)
    private long timestamp;
}
