package com.example.andrei.gushchin.service.outbox;

import com.example.andrei.gushchin.client.UserClient;
import com.example.andrei.gushchin.entity.outbox.OutboxTaskType;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DeleteUserAnalyticsStrategy implements OutboxStrategy {
    private final UserClient userClient;

    @Override
    public OutboxTaskType getStrategy() {
        return OutboxTaskType.DELETE_USER_ANALYTICS;
    }

    @Override
    public void process(JsonNode payload) {
        userClient.deleteUser(
                payload.get("externalUserId").asInt(),
                payload.get("idempotencyKey").asText());
    }
}
