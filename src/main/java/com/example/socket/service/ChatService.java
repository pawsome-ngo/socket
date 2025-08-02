package com.example.socket.service;

import com.example.socket.dto.MessageDto;
import com.example.socket.dto.UserDto;
import com.example.socket.entity.ChatGroup;
import com.example.socket.entity.Message;
import com.example.socket.entity.Participant;
import com.example.socket.entity.User;
import com.example.socket.repository.ChatGroupRepository;
import com.example.socket.repository.MessageRepository;
import com.example.socket.repository.ParticipantRepository;
import com.example.socket.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ChatService {

    @Autowired
    private ChatGroupRepository chatGroupRepository;

    @Autowired
    private ParticipantRepository participantRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserRepository userRepository;

    public List<Participant> getChatGroupsByUserId(Long userId) {
        return participantRepository.findByUserId(userId);
    }

    public List<Message> getMessagesByChatGroupId(String chatId) {
        return messageRepository.findByChatGroup_IdOrderByTimestampAsc(chatId);
    }

    // Corrected method signature to accept four arguments
    public Message saveMessage(String chatId, Long senderId, String text, String clientMessageId) {
        Optional<ChatGroup> chatGroupOptional = chatGroupRepository.findById(chatId);
        Optional<User> senderOptional = userRepository.findById(senderId);

        if (chatGroupOptional.isPresent() && senderOptional.isPresent()) {
            Message message = new Message();
            message.setId(UUID.randomUUID().toString());
            message.setChatGroup(chatGroupOptional.get());
            message.setSender(senderOptional.get());
            message.setText(text);
            message.setClientMessageId(clientMessageId);
            return messageRepository.save(message);
        }
        return null;
    }

    // Method to convert a Message entity to a DTO
    public MessageDto convertToDto(Message message) {
        MessageDto dto = new MessageDto();
        dto.setId(message.getId());
        dto.setText(message.getText());
        dto.setTimestamp(message.getTimestamp());
        dto.setClientMessageId(message.getClientMessageId());

        UserDto senderDto = new UserDto();
        senderDto.setId(message.getSender().getId());
        senderDto.setFirstName(message.getSender().getFirstName());
        senderDto.setLastName(message.getSender().getLastName());
        dto.setSender(senderDto);

        return dto;
    }

    public Participant addUserToChatGroup(String chatId, Long userId) {
        Optional<ChatGroup> chatGroupOptional = chatGroupRepository.findById(chatId);
        Optional<User> userOptional = userRepository.findById(userId);

        if (chatGroupOptional.isPresent() && userOptional.isPresent()) {
            Participant participant = new Participant();
            Participant.ParticipantId participantId = new Participant.ParticipantId();
            participantId.setChatId(chatId);
            participantId.setUserId(userId);
            participant.setId(participantId);
            participant.setChatGroup(chatGroupOptional.get());
            participant.setUser(userOptional.get());
            return participantRepository.save(participant);
        }
        throw new IllegalArgumentException("Chat group or user not found.");
    }

    @Transactional
    public ChatGroup createChatGroupWithUsers(List<Long> userIds) {
        List<User> users = userRepository.findAllById(userIds);
        if (users.size() != userIds.size()) {
            throw new IllegalArgumentException("One or more users not found.");
        }

        List<Participant> existingParticipants = participantRepository.findByUserIdIn(userIds);
        ChatGroup existingGroup = findExistingGroupByParticipants(existingParticipants, userIds);

        if (existingGroup != null) {
            List<Long> existingUserIdsInGroup = existingParticipants.stream()
                    .filter(p -> p.getChatGroup().getId().equals(existingGroup.getId()))
                    .map(p -> p.getUser().getId())
                    .collect(Collectors.toList());

            userIds.stream()
                    .filter(id -> !existingUserIdsInGroup.contains(id))
                    .forEach(id -> addUserToChatGroup(existingGroup.getId(), id));

            return existingGroup;
        }

        ChatGroup newGroup = new ChatGroup();
        newGroup.setId(UUID.randomUUID().toString());
        newGroup.setName("Chat Group");
        chatGroupRepository.save(newGroup);

        for (User user : users) {
            Participant participant = new Participant();
            Participant.ParticipantId participantId = new Participant.ParticipantId();
            participantId.setChatId(newGroup.getId());
            participantId.setUserId(user.getId());
            participant.setId(participantId);
            participant.setChatGroup(newGroup);
            participant.setUser(user);
            participantRepository.save(participant);
        }

        return newGroup;
    }

    private ChatGroup findExistingGroupByParticipants(List<Participant> participants, List<Long> userIds) {
        return participants.stream()
                .collect(Collectors.groupingBy(p -> p.getChatGroup().getId()))
                .entrySet()
                .stream()
                .filter(entry -> entry.getValue().size() == userIds.size())
                .filter(entry -> entry.getValue().stream().map(p -> p.getUser().getId()).collect(Collectors.toSet()).equals(userIds.stream().collect(Collectors.toSet())))
                .findFirst()
                .map(entry -> entry.getValue().get(0).getChatGroup())
                .orElse(null);
    }
}