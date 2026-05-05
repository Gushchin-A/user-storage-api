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
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxService {
    private final OutboxEventRepository outboxEventRepository;
    private final List<OutboxStrategy> strategies;

    private static final String IDEMPOTENCY_KEY = "idempotencyKey";

    @Value("${outbox.processing.batch-size}")
    private int batchSize;

    public void saveUserUpdateAnalyticsEvent(ObjectNode payload) {
        saveEvent(OutboxTaskType.UPDATE_USER_ANALYTICS, payload);
    }

    public void saveUserDeleteAnalyticsEvent(ObjectNode payload) {
        saveEvent(OutboxTaskType.DELETE_USER_ANALYTICS, payload);
    }

    public void processAll() {
        List<OutboxEvent> events = outboxEventRepository.findAllByStatus(
                OutboxStatus.PENDING.name(),
                PageRequest.of(0, batchSize, Sort.by("createdAt").ascending()));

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

        outboxEventRepository.deleteByStatusAndCreatedAtBefore(OutboxStatus.DONE.name(), threshold);
    }

    private void saveEvent(OutboxTaskType type, ObjectNode payload) {
        OutboxEvent event = new OutboxEvent(
                UUID.randomUUID(),
                type.name(),
                payload.get(IDEMPOTENCY_KEY).asText(),
                OutboxStatus.PENDING.name(),
                Instant.now(),
                payload);

        try {
            outboxEventRepository.save(event);
        } catch (DataIntegrityViolationException e) {
            if (log.isDebugEnabled()) {
                log.debug(
                        "Duplicate outbox event skipped, idempotencyKey={}",
                        payload.get(IDEMPOTENCY_KEY).asText());
            }
        }
    }
}
