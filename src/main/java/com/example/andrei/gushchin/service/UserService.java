package com.example.andrei.gushchin.service;

import com.example.andrei.gushchin.dto.CreateUserRequest;
import com.example.andrei.gushchin.dto.UpdateUserRequest;
import com.example.andrei.gushchin.entity.User;
import com.example.andrei.gushchin.exception.UserNotFoundException;
import com.example.andrei.gushchin.repository.UserRepository;
import com.example.andrei.gushchin.service.outbox.OutboxPayloadFields;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    private static final String AGE_MUST_BE_POSITIVE = "Age must be positive";
    private static final String ID_IS_REQUIRED = "Id is required";
    private static final String USER_DATA_IS_REQUIRED = "User data is required";
    private static final String NAME_OR_AGE_IS_REQUIRED = "Name or Age is required";
    private static final String NAME_IS_REQUIRED = "Name is required";
    private static final String AGE_IS_REQUIRED = "Age is required";

    private static final int FAKE_STORE_USER_ID = 1;
    private static final String FAKE_STORE_EMAIL = "somemail4242@yandex.ru";
    private static final String FAKE_STORE_PASSWORD = "qwerty";

    private final UserRepository userRepository;
    private final OutboxService outboxService;
    private final ObjectMapper objectMapper;

    public List<User> findAll() {
        return userRepository.findAllByDeletedFalse();
    }

    public User findById(UUID id) {
        validateId(id);
        return userRepository.findByIdAndDeletedFalse(id).orElseThrow(() -> new UserNotFoundException(id));
    }

    public User create(CreateUserRequest createUserRequest) {
        validateRequest(createUserRequest);
        validateNameRequired(createUserRequest.name());
        validateAgeRequired(createUserRequest.age());

        User user = new User(createUserRequest.name(), createUserRequest.age());

        return userRepository.save(user);
    }

    @Transactional
    public User update(UUID id, UpdateUserRequest updateUserRequest) {
        validateId(id);
        validateRequest(updateUserRequest);
        validatePatch(updateUserRequest);

        User user = userRepository.findByIdAndDeletedFalse(id).orElseThrow(() -> new UserNotFoundException(id));

        if (updateUserRequest.name() != null) {
            validateNameIfPresent(updateUserRequest.name());
            user.setName(updateUserRequest.name());
        }

        if (updateUserRequest.age() != null) {
            validateAgeIfPresent(updateUserRequest.age());
            user.setAge(updateUserRequest.age());
        }

        User savedUser = userRepository.save(user);

        ObjectNode payload = buildUpdateUserPayload(id, savedUser);
        outboxService.saveUserUpdateAnalyticsEvent(payload);

        return savedUser;
    }

    @Transactional
    public void deleteById(UUID id) {
        validateId(id);

        User user = userRepository.findByIdAndDeletedFalse(id).orElseThrow(() -> new UserNotFoundException(id));

        user.setDeleted(true);
        userRepository.save(user);

        ObjectNode payload = buildDeleteUserPayload();
        outboxService.saveUserDeleteAnalyticsEvent(payload);
    }

    private ObjectNode buildUpdateUserPayload(UUID id, User savedUser) {
        ObjectNode payload = objectMapper.createObjectNode();
        payload.put(OutboxPayloadFields.USER_ID, id.toString());
        payload.put(OutboxPayloadFields.EXTERNAL_USER_ID, FAKE_STORE_USER_ID);
        payload.put(OutboxPayloadFields.USERNAME, savedUser.getName());
        payload.put(OutboxPayloadFields.EMAIL, FAKE_STORE_EMAIL);
        payload.put(OutboxPayloadFields.PASSWORD, FAKE_STORE_PASSWORD);

        return payload;
    }

    private ObjectNode buildDeleteUserPayload() {
        ObjectNode payload = objectMapper.createObjectNode();
        payload.put(OutboxPayloadFields.EXTERNAL_USER_ID, FAKE_STORE_USER_ID);

        return payload;
    }

    private void validateId(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException(ID_IS_REQUIRED);
        }
    }

    private void validateRequest(Object request) {
        if (request == null) {
            throw new IllegalArgumentException(USER_DATA_IS_REQUIRED);
        }
    }

    private void validatePatch(UpdateUserRequest updateUserRequest) {
        if (updateUserRequest.name() == null && updateUserRequest.age() == null) {
            throw new IllegalArgumentException(NAME_OR_AGE_IS_REQUIRED);
        }
    }

    private void validateNameIfPresent(String name) {
        if (name.isBlank()) {
            throw new IllegalArgumentException(NAME_IS_REQUIRED);
        }
    }

    private void validateAgeIfPresent(Integer age) {
        if (age <= 0) {
            throw new IllegalArgumentException(AGE_MUST_BE_POSITIVE);
        }
    }

    private void validateNameRequired(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(NAME_IS_REQUIRED);
        }
    }

    private void validateAgeRequired(Integer age) {
        if (age == null) {
            throw new IllegalArgumentException(AGE_IS_REQUIRED);
        }
        if (age <= 0) {
            throw new IllegalArgumentException(AGE_MUST_BE_POSITIVE);
        }
    }
}
