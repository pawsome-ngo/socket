package com.example.socket.repository;

import com.example.socket.entity.Participant;
import com.example.socket.entity.Participant.ParticipantId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ParticipantRepository extends JpaRepository<Participant, ParticipantId> {
    List<Participant> findByUserId(Long userId);
    List<Participant> findByUserIdIn(List<Long> userIds);
}