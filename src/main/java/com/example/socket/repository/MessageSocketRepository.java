package com.example.socket.repository;

import com.example.socket.entity.MessageSocket;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA Repository for the MessageSocket entity.
 * This interface provides CRUD (Create, Read, Update, Delete)
 * operations for the 'message_socket' table without needing to write boilerplate code.
 */
public interface MessageSocketRepository extends JpaRepository<MessageSocket, Long> {
}