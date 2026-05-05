package com.example.andrei.gushchin.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.andrei.gushchin.entity.outbox.OutboxEvent;
import com.example.andrei.gushchin.entity.outbox.OutboxStatus;
import com.example.andrei.gushchin.entity.outbox.OutboxTaskType;
import com.example.andrei.gushchin.repository.OutboxEventRepository;
import com.example.andrei.gushchin.service.outbox.OutboxStrategy;
import com.fasterxml.jackson.databind.JsonNode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

class OutboxServiceTest {
    private final OutboxEventRepository outboxEventRepository = mock(OutboxEventRepository.class);
    private final OutboxStrategy outboxStrategy = mock(OutboxStrategy.class);
    private final OutboxService outboxService = new OutboxService(outboxEventRepository, List.of(outboxStrategy));

    @Test
    void processAllShouldProcessPendingEvents() {
        // given
        OutboxEvent event = new OutboxEvent(
                UUID.randomUUID(),
                OutboxTaskType.UPDATE_USER_ANALYTICS.name(),
                "key",
                OutboxStatus.PENDING.name(),
                Instant.now(),
                mock(JsonNode.class));

        when(outboxEventRepository.findAllByStatus(
                        OutboxStatus.PENDING.name(),
                        PageRequest.of(0, 50, Sort.by("createdAt").ascending())))
                .thenReturn(List.of(event));
        when(outboxStrategy.getStrategy()).thenReturn(OutboxTaskType.UPDATE_USER_ANALYTICS);
        ReflectionTestUtils.setField(outboxService, "batchSize", 50);

        // when
        outboxService.processAll();

        // then
        assertEquals(OutboxStatus.DONE.name(), event.getStatus());
        verify(outboxStrategy).process(event.getPayload());
        verify(outboxEventRepository).save(event);
        verify(outboxStrategy).getStrategy();
    }

    @Test
    void processAllShouldSkipEventWhenStrategyNotFound() {
        // given
        OutboxEvent event = new OutboxEvent(
                UUID.randomUUID(),
                "NOT_FOUND_TYPE",
                "key",
                OutboxStatus.PENDING.name(),
                Instant.now(),
                mock(JsonNode.class));

        when(outboxEventRepository.findAllByStatus(
                        OutboxStatus.PENDING.name(),
                        PageRequest.of(0, 50, Sort.by("createdAt").ascending())))
                .thenReturn(List.of(event));
        when(outboxStrategy.getStrategy()).thenReturn(OutboxTaskType.UPDATE_USER_ANALYTICS);
        ReflectionTestUtils.setField(outboxService, "batchSize", 50);

        // when
        outboxService.processAll();

        // then
        assertEquals(OutboxStatus.PENDING.name(), event.getStatus());
        verify(outboxEventRepository, never()).save(event);
        verify(outboxStrategy, never()).process(event.getPayload());
        verify(outboxStrategy).getStrategy();
    }

    @Test
    void processAllShouldDoNothingWhenNoPendingEvents() {
        // given
        when(outboxEventRepository.findAllByStatus(
                        OutboxStatus.PENDING.name(),
                        PageRequest.of(0, 50, Sort.by("createdAt").ascending())))
                .thenReturn(List.of());
        ReflectionTestUtils.setField(outboxService, "batchSize", 50);

        // when
        outboxService.processAll();

        // then
        verify(outboxStrategy, never()).getStrategy();
        verify(outboxStrategy, never()).process(any());
        verify(outboxEventRepository, never()).save(any());
    }
}
