package com.example.andrei.gushchin.service;

import com.example.andrei.gushchin.entity.outbox.OutboxEvent;
import com.example.andrei.gushchin.entity.outbox.OutboxStatus;
import com.example.andrei.gushchin.entity.outbox.OutboxTaskType;
import com.example.andrei.gushchin.repository.OutboxEventRepository;
import com.example.andrei.gushchin.service.outbox.OutboxStrategy;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OutboxService {
    private final OutboxEventRepository outboxEventRepository;
    private final List<OutboxStrategy> strategies;

    public void saveUserAnalyticsEvent(ObjectNode payload) {
        OutboxEvent event = new OutboxEvent(
                UUID.randomUUID(),
                OutboxTaskType.SEND_USER_ANALYTICS.name(),
                OutboxStatus.PENDING.name(),
                Instant.now(),
                payload);

        outboxEventRepository.save(event);
    }

    public void processAll() {
        List<OutboxEvent> events = outboxEventRepository.findAllByStatus(OutboxStatus.PENDING.name());

        for (OutboxEvent event : events) {
            for (OutboxStrategy strategy : strategies) {
                if (strategy.getStrategy().name().equals(event.getType())) {
                    strategy.process(event.getPayload());
                    event.setStatus(OutboxStatus.DONE.name());
                    outboxEventRepository.save(event);
                    break;
                }
            }
        }
    }

    @Transactional
    public void cleanupOldEvents(Duration ttl) {
        Instant threshold = Instant.now().minus(ttl);

        outboxEventRepository.deleteByStatusAndCreatedAtBefore(
                OutboxStatus.DONE.name(),
                threshold
        );
    }
}
