package com.example.andrei.gushchin.service;

import com.example.andrei.gushchin.exception.BadRequestException;
import com.example.andrei.gushchin.exception.UserNotFoundException;
import com.example.andrei.gushchin.model.User;
import com.example.andrei.gushchin.repository.UserRepository;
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

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public User findById(UUID id) {
        if (id == null) {
            throw new BadRequestException(ID_IS_REQUIRED);
        }

        User user = userRepository.findById(id);
        if (user == null) {
            throw new UserNotFoundException(id);
        }

        return user;
    }

    public User create(User userData) {
        if (userData == null) {
            throw new BadRequestException(USER_DATA_IS_REQUIRED);
        }

        if (userData.getName() == null || userData.getName().isBlank()) {
            throw new BadRequestException(NAME_IS_REQUIRED);
        }

        if (userData.getAge() == null) {
            throw new BadRequestException(AGE_IS_REQUIRED);
        }

        if (userData.getAge() <= 0) {
            throw new BadRequestException(AGE_MUST_BE_POSITIVE);
        }

        return userRepository.create(userData);
    }

    public User update(UUID id, User userPatch) {
        if (id == null) {
            throw new BadRequestException(ID_IS_REQUIRED);
        }

        if (userPatch == null) {
            throw new BadRequestException(USER_DATA_IS_REQUIRED);
        }

        if (userPatch.getName() == null && userPatch.getAge() == null) {
            throw new BadRequestException(NAME_OR_AGE_IS_REQUIRED);
        }

        User toBeUpdated = userRepository.findById(id);
        if (toBeUpdated == null) {
            throw new UserNotFoundException(id);
        }

        if (userPatch.getName() != null) {
            if (userPatch.getName().isBlank()) {
                throw new BadRequestException("Name cannot be blank");
            }
            toBeUpdated.setName(userPatch.getName());
        }

        if (userPatch.getAge() != null) {
            if (userPatch.getAge() <= 0) {
                throw new BadRequestException(AGE_MUST_BE_POSITIVE);
            }
            toBeUpdated.setAge(userPatch.getAge());
        }

        return userRepository.save(toBeUpdated);
    }

    public void deleteById(UUID id) {
        if (id == null) {
            throw new BadRequestException(ID_IS_REQUIRED);
        }

        if (!userRepository.deleteById(id)) {
            throw new UserNotFoundException(id);
        }
    }
}
