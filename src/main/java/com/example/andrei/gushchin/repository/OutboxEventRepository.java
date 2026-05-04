package com.example.andrei.gushchin.repository;

import com.example.andrei.gushchin.entity.outbox.OutboxEvent;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, UUID> {}
