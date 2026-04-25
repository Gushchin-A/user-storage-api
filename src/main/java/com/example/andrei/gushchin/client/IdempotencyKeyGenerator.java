package com.example.andrei.gushchin.client;

import com.example.andrei.gushchin.dto.UpdateUserRequest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

public final class IdempotencyKeyGenerator {
    private static final String USER_ID_PART = "|userId=";
    private static final String USER_NAME_PART = "|name=";
    private static final String USER_AGE_PART = "|age=";
    private static final String NULL_VALUE = "<null>";

    private static final String REQUEST_UPDATE = "USER_UPDATE";
    private static final String REQUEST_DELETE = "USER_DELETE";

    private IdempotencyKeyGenerator() {}

    public static String buildUpdateKey(UUID userId, UpdateUserRequest request) {
        String parameters = REQUEST_UPDATE
                + USER_ID_PART
                + userId
                + USER_NAME_PART
                + (request.name() != null ? request.name() : NULL_VALUE)
                + USER_AGE_PART
                + (request.age() != null ? request.age() : NULL_VALUE);

        return sha256(parameters);
    }

    public static String buildDeleteKey(UUID userId) {
        String parameters = REQUEST_DELETE + USER_ID_PART + userId;

        return sha256(parameters);
    }

    private static String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm is not available", ex);
        }
    }
}
