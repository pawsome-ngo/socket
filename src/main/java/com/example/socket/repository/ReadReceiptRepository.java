package com.example.socket.repository;

import com.example.socket.entity.Message;
import com.example.socket.entity.ReadReceipt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ReadReceiptRepository extends JpaRepository<ReadReceipt, Long> {
    Optional<ReadReceipt> findByMessageIdAndUserId(String messageId, Long userId);
    List<ReadReceipt> findByMessageIn(List<Message> messages);
}