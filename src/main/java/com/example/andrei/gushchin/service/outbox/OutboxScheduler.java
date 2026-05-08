package com.example.andrei.gushchin.service.outbox;

import com.example.andrei.gushchin.service.OutboxService;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OutboxScheduler {
    private final OutboxService outboxService;

    @Value("${outbox.cleanup.ttl}")
    private Duration ttl;

    @Scheduled(fixedDelayString = "${outbox.processing.fixed-delay}")
    @SchedulerLock(
            name = "OutboxScheduler_processOutbox",
            lockAtMostFor = "${outbox.processing.lock-at-most-for}",
            lockAtLeastFor = "${outbox.processing.lock-at-least-for}")
    public void processOutbox() {
        outboxService.processAll();
    }

    @Scheduled(fixedDelayString = "${outbox.cleanup.fixed-delay}")
    @SchedulerLock(
            name = "OutboxScheduler_cleanup",
            lockAtMostFor = "${outbox.cleanup.lock-at-most-for}",
            lockAtLeastFor = "${outbox.cleanup.lock-at-least-for}")
    public void cleanup() {
        outboxService.cleanupOldEvents(ttl);
    }
}
