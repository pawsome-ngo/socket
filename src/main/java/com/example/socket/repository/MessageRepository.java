package com.example.socket.repository;

import com.example.socket.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, String> {
    List<Message> findByChatGroup_IdOrderByTimestampAsc(String chatId);
}