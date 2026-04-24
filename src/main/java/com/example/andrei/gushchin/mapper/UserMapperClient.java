package com.example.andrei.gushchin.mapper;

import com.example.andrei.gushchin.client.dto.UpdateUserClientRequest;
import com.example.andrei.gushchin.entity.User;

public final class UserMapperClient {

    private UserMapperClient() {}

    public static UpdateUserClientRequest toRequestUpdateFakeStore(User user) {
        return new UpdateUserClientRequest(1, user.getName(), "somemail4242@yandex.ru", "qwerty");
    }
}
