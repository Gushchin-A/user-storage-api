package com.example.andrei.gushchin.service;

import com.example.andrei.gushchin.dto.CreateUserRequest;
import com.example.andrei.gushchin.dto.UpdateUserRequest;
import com.example.andrei.gushchin.entity.User;
import com.example.andrei.gushchin.repository.UserRepository;
import java.util.List;
import java.util.NoSuchElementException;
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

    public List<User> findAll() {
        return userRepository.findAllByIsDeletedFalse();
    }

    public User findById(UUID id) {
        validateId(id);
        return userRepository
                .findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NoSuchElementException(USER_NOT_FOUND + id));
    }

    public User create(CreateUserRequest createUserRequest) {
        validateRequest(createUserRequest);
        validateNameRequired(createUserRequest.name());
        validateAgeRequired(createUserRequest.age());

        User user = new User(UUID.randomUUID(), createUserRequest.name(), createUserRequest.age());

        return userRepository.save(user);
    }

    public User update(UUID id, UpdateUserRequest updateUserRequest) {
        validateId(id);
        validateRequest(updateUserRequest);
        validatePatch(updateUserRequest);

        User user = userRepository
                .findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NoSuchElementException(USER_NOT_FOUND + id));

        if (updateUserRequest.name() != null) {
            validateNameIfPresent(updateUserRequest.name());
            user.setName(updateUserRequest.name());
        }

        if (updateUserRequest.age() != null) {
            validateAgeIfPresent(updateUserRequest.age());
            user.setAge(updateUserRequest.age());
        }

        return userRepository.save(user);
    }

    public void deleteById(UUID id) {
        validateId(id);

        User user = userRepository
                .findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NoSuchElementException(USER_NOT_FOUND + id));

        user.setIsDeleted(true);
        userRepository.save(user);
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
