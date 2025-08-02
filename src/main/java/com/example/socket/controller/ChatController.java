package com.example.socket.controller;

import com.example.socket.dto.ChatGroupDto;
import com.example.socket.dto.MessageDto;
import com.example.socket.dto.ParticipantDto;
import com.example.socket.dto.UserDto;
import com.example.socket.entity.ChatGroup;
import com.example.socket.entity.Message;
import com.example.socket.entity.Participant;
import com.example.socket.entity.User;
import com.example.socket.repository.CredentialsRepository;
import com.example.socket.repository.ParticipantRepository;
import com.example.socket.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @Autowired
    private CredentialsRepository credentialsRepository;

    @Autowired
    private ParticipantRepository participantRepository;

    @GetMapping("/groups")
    public ResponseEntity<List<ParticipantDto>> getChatGroupsForUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        Long userId = credentialsRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found")).getUser().getId();

        List<Participant> participants = chatService.getChatGroupsByUserId(userId);

        // Convert entities to DTOs before returning
        List<ParticipantDto> participantDtos = participants.stream()
                .map(participant -> {
                    ParticipantDto dto = new ParticipantDto();
                    ChatGroupDto chatGroupDto = new ChatGroupDto();
                    chatGroupDto.setId(participant.getChatGroup().getId());
                    chatGroupDto.setName(participant.getChatGroup().getName());
                    dto.setChatGroup(chatGroupDto);
                    return dto;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(participantDtos);
    }

    @GetMapping("/messages/{chatId}")
    public ResponseEntity<List<MessageDto>> getChatMessages(@PathVariable String chatId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        Long userId = credentialsRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found")).getUser().getId();

        // Check if the user is a participant of the chat group
        boolean isParticipant = participantRepository.findByUserId(userId).stream()
                .anyMatch(p -> p.getChatGroup().getId().equals(chatId));

        if (!isParticipant) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        List<Message> messages = chatService.getMessagesByChatGroupId(chatId);

        // Convert Message entities to DTOs before returning
        List<MessageDto> messageDtos = messages.stream()
                .map(message -> {
                    MessageDto dto = new MessageDto();
                    dto.setId(message.getId());
                    dto.setText(message.getText());
                    dto.setTimestamp(message.getTimestamp());

                    UserDto senderDto = new UserDto();
                    senderDto.setId(message.getSender().getId());
                    senderDto.setFirstName(message.getSender().getFirstName());
                    senderDto.setLastName(message.getSender().getLastName());
                    dto.setSender(senderDto);

                    return dto;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(messageDtos);
    }


    @PostMapping("/groups/{chatId}/add-user")
    public ResponseEntity<?> addUserToGroup(@PathVariable String chatId, @RequestBody Map<String, String> body) {
        String usernameToAdd = body.get("username");
        User userToAdd = credentialsRepository.findByUsername(usernameToAdd)
                .orElseThrow(() -> new RuntimeException("User to add not found.")).getUser();

        try {
            chatService.addUserToChatGroup(chatId, userToAdd.getId());
            return ResponseEntity.ok("User added to chat group successfully.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/groups/create-or-add")
    public ResponseEntity<?> createOrAddUsersToChatGroup(@RequestBody List<Long> userIds) {
        try {
            ChatGroup chatGroup = chatService.createChatGroupWithUsers(userIds);
            return ResponseEntity.ok(chatGroup);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}