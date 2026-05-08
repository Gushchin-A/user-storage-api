package com.example.andrei.gushchin.service.outbox;

import com.example.andrei.gushchin.entity.outbox.OutboxEvent;
import com.example.andrei.gushchin.entity.outbox.OutboxTaskType;

public interface OutboxStrategy {

    OutboxTaskType getStrategy();

    void process(OutboxEvent event);
}
