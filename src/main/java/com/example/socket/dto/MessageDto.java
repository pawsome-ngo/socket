package com.example.socket.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class MessageDto {
    private String id;
    private String text;
    private LocalDateTime timestamp;
    private UserDto sender;
    private String clientMessageId; // Added this field to resolve the error
}