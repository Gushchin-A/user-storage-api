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
public class OutboxCleanupScheduler {
    private final OutboxService outboxService;

    @Value("${outbox.cleanup.ttl}")
    private Duration ttl;

    @Scheduled(fixedDelayString = "${outbox.cleanup.fixed-delay}")
    @SchedulerLock(name = "OutboxCleanupScheduler_cleanup")
    public void cleanup() {
        outboxService.cleanupOldEvents(ttl);
    }
}
