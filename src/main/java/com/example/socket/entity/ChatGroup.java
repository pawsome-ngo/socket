package com.example.socket.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "chat_groups")
@Getter
@Setter
public class ChatGroup {

    @Id
    private String id; // UUID

    @Column(nullable = false)
    private String name;

    @Column(name = "last_message_id")
    private String lastMessageId;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}