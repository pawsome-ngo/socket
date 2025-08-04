package com.example.socket.controller;

import com.example.socket.dto.MessageDto;
import com.example.socket.entity.Message;
import com.example.socket.repository.CredentialsRepository;
import com.example.socket.repository.ParticipantRepository;
import com.example.socket.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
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

    @MessageMapping("/chat/{chatId}/send")
    public void sendMessageToGroup(Authentication authentication, @DestinationVariable String chatId, @Payload Map<String, String> payload) {
        String username = authentication.getName();
        Long senderId = credentialsRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Sender not found")).getUser().getId();

        boolean isParticipant = participantRepository.findByUserId(senderId).stream()
                .anyMatch(p -> p.getChatGroup().getId().equals(chatId));

        if (isParticipant) {
            String text = payload.get("text");
            String clientMessageId = payload.get("clientMessageId");
            String parentMessageId = payload.get("parentMessageId");

            MessageDto messageDto = chatService.saveMessage(chatId, senderId, text, clientMessageId, parentMessageId);
            if (messageDto != null) {
                messagingTemplate.convertAndSend("/topic/chat/" + chatId, messageDto);
            }
        }
    }

    @MessageMapping("/chat/{chatId}/react")
    public void addReactionToMessage(Authentication authentication, @DestinationVariable String chatId, @Payload Map<String, String> payload) {
        String username = authentication.getName();
        Long userId = credentialsRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found")).getUser().getId();

        String messageId = payload.get("messageId");
        String reaction = payload.get("reaction");

        // The service now returns the updated DTO directly
        MessageDto messageDto = chatService.addReaction(messageId, userId, reaction);
        if (messageDto != null) {
            messagingTemplate.convertAndSend("/topic/chat/" + chatId, messageDto);
        }
    }

    @MessageMapping("/chat/{chatId}/read")
    public void markMessageAsRead(Authentication authentication, @DestinationVariable String chatId, @Payload Map<String, String> payload) {
        String username = authentication.getName();
        Long userId = credentialsRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found")).getUser().getId();
        String messageId = payload.get("messageId");

        chatService.markMessageAsRead(messageId, userId);

        // Broadcast the updated message with the new read receipt
        Message message = chatService.getMessagesByChatGroupId(chatId).stream()
                .filter(m -> m.getId().equals(messageId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Message not found"));

        MessageDto messageDto = chatService.convertToDto(message);
        messagingTemplate.convertAndSend("/topic/chat/" + chatId, messageDto);
    }
}