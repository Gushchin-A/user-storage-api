package com.example.andrei.gushchin.service;

import static com.example.andrei.gushchin.mapper.UserMapperClient.toRequestUpdateFakeStore;

import com.example.andrei.gushchin.client.IdempotencyKeyGenerator;
import com.example.andrei.gushchin.client.UserClient;
import com.example.andrei.gushchin.client.dto.UpdateUserClientRequest;
import com.example.andrei.gushchin.dto.CreateUserRequest;
import com.example.andrei.gushchin.dto.UpdateUserRequest;
import com.example.andrei.gushchin.entity.User;
import com.example.andrei.gushchin.entity.outbox.OutboxEvent;
import com.example.andrei.gushchin.entity.outbox.OutboxStatus;
import com.example.andrei.gushchin.entity.outbox.OutboxTaskType;
import com.example.andrei.gushchin.exception.UserNotFoundException;
import com.example.andrei.gushchin.repository.OutboxEventRepository;
import com.example.andrei.gushchin.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private static final String AGE_MUST_BE_POSITIVE = "Age must be positive";
    private static final String ID_IS_REQUIRED = "Id is required";
    private static final String USER_DATA_IS_REQUIRED = "User data is required";
    private static final String NAME_OR_AGE_IS_REQUIRED = "Name or Age is required";
    private static final String NAME_IS_REQUIRED = "Name is required";
    private static final String AGE_IS_REQUIRED = "Age is required";

    private final UserRepository userRepository;
    private final UserClient userClient;
    private final OutboxEventRepository outboxEventRepository;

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

        ObjectMapper mapper = new ObjectMapper();
        ObjectNode payload = mapper.createObjectNode();
        payload.put("userId", id.toString());
        payload.put("action", "UPDATE");

        OutboxEvent event = new OutboxEvent();
        event.setId(UUID.randomUUID());
        event.setType(OutboxTaskType.SEND_USER_ANALYTICS.name());
        event.setStatus(OutboxStatus.PENDING.name());
        event.setCreatedAt(Instant.now());
        event.setPayload(payload);

        outboxEventRepository.save(event);

        UpdateUserClientRequest clientRequest = toRequestUpdateFakeStore(savedUser);
        userClient.updateUser(
                clientRequest.id(), IdempotencyKeyGenerator.buildUpdateKey(id, updateUserRequest), clientRequest);

        return savedUser;
    }

    public void deleteById(UUID id) {
        validateId(id);

        User user = userRepository.findByIdAndDeletedFalse(id).orElseThrow(() -> new UserNotFoundException(id));

        user.setDeleted(true);
        userRepository.save(user);

        userClient.deleteUser(1, IdempotencyKeyGenerator.buildDeleteKey(id));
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
