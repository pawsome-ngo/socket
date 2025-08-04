package com.example.socket.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Getter
@Setter
public class MessageDto {
    private String id;
    private String text;
    private LocalDateTime timestamp;
    private UserDto sender;
    private String clientMessageId;
    private String parentMessageId; // New field for replies
    private Map<String, List<UserDto>> reactions; // New field for reactions
    private List<UserDto> seenBy; // New field for read receipts
}