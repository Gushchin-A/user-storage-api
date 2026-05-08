package com.example.andrei.gushchin.service.outbox;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.example.andrei.gushchin.client.UserClient;
import com.example.andrei.gushchin.client.dto.UpdateUserClientRequest;
import com.example.andrei.gushchin.entity.outbox.OutboxEvent;
import com.example.andrei.gushchin.entity.outbox.OutboxStatus;
import com.example.andrei.gushchin.entity.outbox.OutboxTaskType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class UpdateUserAnalyticsStrategyTest {
    private final UserClient userClient = mock(UserClient.class);
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final UpdateUserAnalyticsStrategy strategy = new UpdateUserAnalyticsStrategy(userClient, objectMapper);

    @Test
    void processShouldSendUpdateUserRequest() {
        // given
        UUID eventId = UUID.randomUUID();

        ObjectNode payload = objectMapper.createObjectNode();
        payload.put(OutboxPayloadFields.EXTERNAL_USER_ID, 1);
        payload.put(OutboxPayloadFields.USERNAME, "Mike");
        payload.put(OutboxPayloadFields.EMAIL, "somemail4242@yandex.ru");
        payload.put(OutboxPayloadFields.PASSWORD, "qwerty");

        OutboxEvent event =
                new OutboxEvent(eventId, OutboxTaskType.UPDATE_USER_ANALYTICS, OutboxStatus.PENDING, payload);

        // when
        strategy.process(event);

        // then
        UpdateUserClientRequest request = new UpdateUserClientRequest(1, "Mike", "somemail4242@yandex.ru", "qwerty");
        verify(userClient).updateUser(1, eventId.toString(), request);
    }
}
