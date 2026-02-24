package com.example.andrei.gushchin.dto;

import java.util.UUID;

public record UserResponse(UUID id, String name, Integer age) {}
