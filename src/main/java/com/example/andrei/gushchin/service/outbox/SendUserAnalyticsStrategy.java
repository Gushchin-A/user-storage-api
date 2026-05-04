package com.example.andrei.gushchin.service.outbox;

import com.example.andrei.gushchin.entity.outbox.OutboxTaskType;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

@Component
public class SendUserAnalyticsStrategy implements OutboxStrategy {

    @Override
    public OutboxTaskType getStrategy() {
        return OutboxTaskType.SEND_USER_ANALYTICS;
    }

    @Override
    public void process(JsonNode payload) {
        System.out.println("Check sending analytics for payload: " + payload);
    }
}
