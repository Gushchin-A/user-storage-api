package com.example.andrei.gushchin.service.outbox;

import com.example.andrei.gushchin.entity.outbox.OutboxTaskType;
import com.fasterxml.jackson.databind.JsonNode;

public interface OutboxStrategy {

    OutboxTaskType getStrategy();

    void process(JsonNode payload);
}
