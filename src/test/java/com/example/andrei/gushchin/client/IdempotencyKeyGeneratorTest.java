package com.example.andrei.gushchin.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.example.andrei.gushchin.dto.UpdateUserRequest;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class IdempotencyKeyGeneratorTest {
    private static final String TERRY = "Terry";
    private static final String ROSA = "Rosa";
    private static final int AGE_25 = 25;

    @Test
    void buildUpdateKeyReturnSameHashForSameRequest() {
        UUID id = UUID.randomUUID();
        UpdateUserRequest request = new UpdateUserRequest(TERRY, AGE_25);

        String first = IdempotencyKeyGenerator.buildUpdateKey(id, request);
        String second = IdempotencyKeyGenerator.buildUpdateKey(id, request);

        assertEquals(first, second);
    }

    @Test
    void buildUpdateKeyReturnSameHashForSameRequestOneFieldNull() {
        UUID id = UUID.randomUUID();
        UpdateUserRequest request = new UpdateUserRequest(null, AGE_25);

        String first = IdempotencyKeyGenerator.buildUpdateKey(id, request);
        String second = IdempotencyKeyGenerator.buildUpdateKey(id, request);

        assertEquals(first, second);
    }

    @Test
    void buildUpdateKeyReturnDifferentHashForDifferentRequest() {
        UUID id = UUID.randomUUID();
        UpdateUserRequest request1 = new UpdateUserRequest(null, AGE_25);
        UpdateUserRequest request2 = new UpdateUserRequest(TERRY, AGE_25);
        UpdateUserRequest request3 = new UpdateUserRequest(ROSA, AGE_25);

        String first = IdempotencyKeyGenerator.buildUpdateKey(id, request1);
        String second = IdempotencyKeyGenerator.buildUpdateKey(id, request2);
        String third = IdempotencyKeyGenerator.buildUpdateKey(id, request3);

        assertNotEquals(first, second);
        assertNotEquals(first, third);
        assertNotEquals(second, third);
    }

    @Test
    void buildDeleteKeyReturnSameHashForSameUserId() {
        UUID id = UUID.randomUUID();

        String first = IdempotencyKeyGenerator.buildDeleteKey(id);
        String second = IdempotencyKeyGenerator.buildDeleteKey(id);

        assertEquals(first, second);
    }

    @Test
    void buildDeleteKeyReturnDifferentHashForDifferentUserId() {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();

        String first = IdempotencyKeyGenerator.buildDeleteKey(id1);
        String second = IdempotencyKeyGenerator.buildDeleteKey(id2);

        assertNotEquals(first, second);
    }
}
