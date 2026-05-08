package com.example.andrei.gushchin.service.outbox;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.example.andrei.gushchin.client.UserClient;
import com.example.andrei.gushchin.entity.outbox.OutboxEvent;
import com.example.andrei.gushchin.entity.outbox.OutboxStatus;
import com.example.andrei.gushchin.entity.outbox.OutboxTaskType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class DeleteUserAnalyticsStrategyTest {
    private final UserClient userClient = mock(UserClient.class);
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final DeleteUserAnalyticsStrategy strategy = new DeleteUserAnalyticsStrategy(userClient, objectMapper);

    @Test
    void processShouldSendDeleteUserRequest() {
        // given
        UUID eventId = UUID.randomUUID();

        ObjectNode payload = objectMapper.createObjectNode();
        payload.put(OutboxPayloadFields.EXTERNAL_USER_ID, 1);

        OutboxEvent event =
                new OutboxEvent(eventId, OutboxTaskType.DELETE_USER_ANALYTICS, OutboxStatus.PENDING, payload);

        // when
        strategy.process(event);

        // then
        verify(userClient).deleteUser(1, event.getId().toString());
    }
}
