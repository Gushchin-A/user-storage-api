package com.example.andrei.gushchin.service.outbox;

import com.example.andrei.gushchin.client.UserClient;
import com.example.andrei.gushchin.client.dto.UpdateUserClientRequest;
import com.example.andrei.gushchin.entity.outbox.OutboxEvent;
import com.example.andrei.gushchin.entity.outbox.OutboxTaskType;
import com.example.andrei.gushchin.service.outbox.payload.UpdateUserAnalyticsPayload;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UpdateUserAnalyticsStrategy implements OutboxStrategy {
    private final UserClient userClient;
    private final ObjectMapper objectMapper;

    @Override
    public OutboxTaskType getStrategy() {
        return OutboxTaskType.UPDATE_USER_ANALYTICS;
    }

    @SneakyThrows
    @Override
    public void process(OutboxEvent event) {
        UpdateUserAnalyticsPayload payload =
                objectMapper.treeToValue(event.getPayload(), UpdateUserAnalyticsPayload.class);

        UpdateUserClientRequest request = new UpdateUserClientRequest(
                payload.externalUserId(), payload.username(), payload.email(), payload.password());

        userClient.updateUser(request.id(), event.getId().toString(), request);
    }
}
