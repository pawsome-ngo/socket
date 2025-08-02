package com.example.socket.controller;

import com.example.socket.entity.Message;
import com.example.socket.repository.CredentialsRepository;
import com.example.socket.repository.ParticipantRepository;
import com.example.socket.service.ChatService;
import com.example.socket.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

import java.util.Collections;
import java.util.Map;

@Controller
public class WebSocketController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private ChatService chatService;

    @Autowired
    private CredentialsRepository credentialsRepository;

    @Autowired
    private ParticipantRepository participantRepository;

    /**
     * Handles incoming WebSocket messages for a specific chat group.
     * The method saves the message to the database and then broadcasts it to all
     * subscribers of the chat group's topic.
     *
     * @param authentication The authenticated user.
     * @param chatId The ID of the chat group.
     * @param payload The message payload from the client.
     */
    @MessageMapping("/chat/{chatId}")
    public void sendMessageToGroup(Authentication authentication, @DestinationVariable String chatId, @Payload Map<String, String> payload) {
        String username = authentication.getName();
        Long senderId = credentialsRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Sender not found")).getUser().getId();

        // Check if the sender is a participant of the chat group
        boolean isParticipant = participantRepository.findByUserId(senderId).stream()
                .anyMatch(p -> p.getChatGroup().getId().equals(chatId));

        if (isParticipant) {
            String text = payload.get("text");
            Message savedMessage = chatService.saveMessage(chatId, senderId, text);
            if (savedMessage != null) {
                // Broadcast the message to all clients subscribed to this chat group's topic
                messagingTemplate.convertAndSend("/topic/chat/" + chatId, savedMessage);
            }
        }
    }
}