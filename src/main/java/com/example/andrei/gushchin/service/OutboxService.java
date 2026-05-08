package com.example.andrei.gushchin.service;

import com.example.andrei.gushchin.entity.outbox.OutboxEvent;
import com.example.andrei.gushchin.entity.outbox.OutboxStatus;
import com.example.andrei.gushchin.entity.outbox.OutboxTaskType;
import com.example.andrei.gushchin.repository.OutboxEventRepository;
import com.example.andrei.gushchin.service.outbox.OutboxStrategy;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.transaction.Transactional;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxService {
    private final OutboxEventRepository outboxEventRepository;
    private final Map<OutboxTaskType, OutboxStrategy> strategies;

    @Value("${outbox.processing.batch-size}")
    private int batchSize;

    public void saveUserUpdateAnalyticsEvent(ObjectNode payload) {
        createEvent(OutboxTaskType.UPDATE_USER_ANALYTICS, payload);
    }

    public void saveUserDeleteAnalyticsEvent(ObjectNode payload) {
        createEvent(OutboxTaskType.DELETE_USER_ANALYTICS, payload);
    }

    public void processAll() {
        List<OutboxEvent> events = outboxEventRepository.findAllByStatus(
                OutboxStatus.PENDING,
                PageRequest.of(0, batchSize, Sort.by("createdAt").ascending()));

        for (OutboxEvent event : events) {
            OutboxStrategy strategy = strategies.get(event.getType());
            if (strategy != null) {
                strategy.process(event);
                event.setStatus(OutboxStatus.DONE);
                outboxEventRepository.save(event);
            }
        }
    }

    @Transactional
    public void cleanupOldEvents(Duration ttl) {
        Instant threshold = Instant.now().minus(ttl);

        outboxEventRepository.deleteByStatusAndCreatedAtBefore(OutboxStatus.DONE, threshold);
    }

    private void createEvent(OutboxTaskType type, ObjectNode payload) {
        OutboxEvent event = new OutboxEvent(UUID.randomUUID(), type, OutboxStatus.PENDING, payload);

        outboxEventRepository.save(event);
    }
}
