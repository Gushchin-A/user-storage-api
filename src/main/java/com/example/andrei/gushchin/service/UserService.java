package com.example.andrei.gushchin.service;

import com.example.andrei.gushchin.dto.CreateUserRequest;
import com.example.andrei.gushchin.dto.UpdateUserRequest;
import com.example.andrei.gushchin.model.UserEntity;
import com.example.andrei.gushchin.repository.UserRepository;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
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
    private static final String USER_NOT_FOUND = "User not found: ";

    private final UserRepository userRepository;

    public List<UserEntity> findAll() {
        return userRepository.findAll();
    }

    public UserEntity findById(UUID id) {
        validateId(id);
        return userRepository.findById(id).orElseThrow(() -> new NoSuchElementException(USER_NOT_FOUND + id));
    }

    public UserEntity create(CreateUserRequest createUserRequest) {
        validateRequest(createUserRequest);
        validateNameRequired(createUserRequest.name());
        validateAgeRequired(createUserRequest.age());

        UserEntity userEntity = new UserEntity(UUID.randomUUID(), createUserRequest.name(), createUserRequest.age());

        return userRepository.save(userEntity);
    }

    public UserEntity update(UUID id, UpdateUserRequest updateUserRequest) {
        validateId(id);
        validateRequest(updateUserRequest);
        validatePatch(updateUserRequest);

        Optional<UserEntity> optionalOldUserEntity = userRepository.findById(id);
        if (optionalOldUserEntity.isEmpty()) {
            throw new NoSuchElementException(USER_NOT_FOUND + id);
        }

        UserEntity userEntity = optionalOldUserEntity.get();

        if (updateUserRequest.name() != null) {
            validateNameIfPresent(updateUserRequest.name());
            userEntity.setName(updateUserRequest.name());
        }

        if (updateUserRequest.age() != null) {
            validateAgeIfPresent(updateUserRequest.age());
            userEntity.setAge(updateUserRequest.age());
        }

        return userRepository.save(userEntity);
    }

    public void deleteById(UUID id) {
        validateId(id);

        if (!userRepository.existsById(id)) {
            throw new NoSuchElementException(USER_NOT_FOUND + id);
        }

        userRepository.deleteById(id);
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
