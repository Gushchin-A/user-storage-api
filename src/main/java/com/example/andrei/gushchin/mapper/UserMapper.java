package com.example.andrei.gushchin.mapper;

import com.example.andrei.gushchin.dto.UserResponse;
import com.example.andrei.gushchin.entity.User;

public final class UserMapper {

    private UserMapper() {}

    public static UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getAge());
    }
}
