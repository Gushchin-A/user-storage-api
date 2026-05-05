package com.example.andrei.gushchin.service.outbox;

import com.example.andrei.gushchin.client.UserClient;
import com.example.andrei.gushchin.client.dto.UpdateUserClientRequest;
import com.example.andrei.gushchin.entity.outbox.OutboxTaskType;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UpdateUserAnalyticsStrategy implements OutboxStrategy {
    private final UserClient userClient;

    @Override
    public OutboxTaskType getStrategy() {
        return OutboxTaskType.UPDATE_USER_ANALYTICS;
    }

    @Override
    public void process(JsonNode payload) {
        UpdateUserClientRequest request = new UpdateUserClientRequest(
                payload.get("externalUserId").asInt(),
                payload.get("username").asText(),
                payload.get("email").asText(),
                payload.get("password").asText());

        userClient.updateUser(request.id(), payload.get("idempotencyKey").asText(), request);
    }
}
