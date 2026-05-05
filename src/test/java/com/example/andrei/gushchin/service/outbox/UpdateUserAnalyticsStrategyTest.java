package com.example.andrei.gushchin.service.outbox;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.example.andrei.gushchin.client.UserClient;
import com.example.andrei.gushchin.client.dto.UpdateUserClientRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;

class UpdateUserAnalyticsStrategyTest {
    private final UserClient userClient = mock(UserClient.class);
    private final UpdateUserAnalyticsStrategy strategy = new UpdateUserAnalyticsStrategy(userClient);

    @Test
    void processShouldSendUpdateUserRequest() {
        // given
        ObjectNode payload = new ObjectMapper().createObjectNode();
        payload.put("externalUserId", 1);
        payload.put("username", "Mike");
        payload.put("email", "somemail4242@yandex.ru");
        payload.put("password", "qwerty");
        payload.put("idempotencyKey", "key");

        // when
        strategy.process(payload);

        // then
        UpdateUserClientRequest request = new UpdateUserClientRequest(1, "Mike", "somemail4242@yandex.ru", "qwerty");
        verify(userClient).updateUser(1, "key", request);
    }
}
