package com.example.andrei.gushchin.service.outbox.payload;

public record UpdateUserAnalyticsPayload(Integer externalUserId, String username, String email, String password) {}
