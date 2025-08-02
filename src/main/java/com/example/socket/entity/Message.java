package com.example.socket.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "messages")
@Getter
@Setter
public class Message {

    @Id
    private String id; // UUID

    @ManyToOne
    @JoinColumn(name = "chat_id", nullable = false)
    private ChatGroup chatGroup;

    @ManyToOne
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String text;

    @Column(name = "client_message_id")
    private String clientMessageId; // New field to store client ID

    @Column(nullable = false)
    private LocalDateTime timestamp = LocalDateTime.now();
}