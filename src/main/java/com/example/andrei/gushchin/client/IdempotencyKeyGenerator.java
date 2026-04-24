package com.example.andrei.gushchin.client;

import com.example.andrei.gushchin.dto.UpdateUserRequest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

public final class IdempotencyKeyGenerator {

    private IdempotencyKeyGenerator() {}

    public static String buildUpdateKey(UUID userId, UpdateUserRequest request) {
        String parameters = "USER_UPDATE"
                + "|userId=" + userId
                + "|name=" + (request.name() != null ? request.name() : "<null>")
                + "|age=" + (request.age() != null ? request.age() : "<null>");

        return sha256(parameters);
    }

    public static String buildDeleteKey(UUID userId) {
        String parameters = "USER_DELETE" + "|userId=" + userId;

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
