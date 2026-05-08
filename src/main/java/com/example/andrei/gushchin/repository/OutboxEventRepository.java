package com.example.andrei.gushchin.repository;

import com.example.andrei.gushchin.entity.outbox.OutboxEvent;
import com.example.andrei.gushchin.entity.outbox.OutboxStatus;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, UUID> {

    List<OutboxEvent> findAllByStatus(OutboxStatus status, Pageable pageable);

    void deleteByStatusAndCreatedAtBefore(OutboxStatus status, Instant time);
}
