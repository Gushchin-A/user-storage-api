package com.example.andrei.gushchin.mapper;

import com.example.andrei.gushchin.dto.UserResponse;
import com.example.andrei.gushchin.model.User;

public final class UserMapper {

    private UserMapper() {}

    public static UserResponse toResponse(User user) {
        return new UserResponse(user.id(), user.name(), user.age());
    }
}
