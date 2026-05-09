package com.example.andrei.gushchin.service.outbox;

import com.example.andrei.gushchin.client.UserClient;
import com.example.andrei.gushchin.entity.outbox.OutboxEvent;
import com.example.andrei.gushchin.entity.outbox.OutboxTaskType;
import com.example.andrei.gushchin.service.outbox.payload.DeleteUserAnalyticsPayload;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DeleteUserAnalyticsStrategy implements OutboxStrategy {
    private final UserClient userClient;
    private final ObjectMapper objectMapper;

    @Override
    public OutboxTaskType getStrategy() {
        return OutboxTaskType.DELETE_USER_ANALYTICS;
    }

    @SneakyThrows
    @Override
    public void process(OutboxEvent event) {
        DeleteUserAnalyticsPayload payload =
                objectMapper.treeToValue(event.getPayload(), DeleteUserAnalyticsPayload.class);
        userClient.deleteUser(payload.externalUserId(), event.getId().toString());
    }
}
