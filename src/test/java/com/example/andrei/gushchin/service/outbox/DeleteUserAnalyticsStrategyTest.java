package com.example.andrei.gushchin.service.outbox;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.example.andrei.gushchin.client.UserClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;

class DeleteUserAnalyticsStrategyTest {
    private final UserClient userClient = mock(UserClient.class);
    private final DeleteUserAnalyticsStrategy strategy = new DeleteUserAnalyticsStrategy(userClient);

    @Test
    void processShouldSendDeleteUserRequest() {
        // given
        ObjectNode payload = new ObjectMapper().createObjectNode();
        payload.put("externalUserId", 1);
        payload.put("idempotencyKey", "key");

        // when
        strategy.process(payload);

        // then
        verify(userClient).deleteUser(1, "key");
    }
}
