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
    private final UserRepository userRepository;

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public User findById(UUID id) {
        User user = userRepository.findById(id);
        if (user == null) {
            throw new UserNotFoundException(id);
        }
        return user;
    }

    public User create(User userData) {
        if (userData.getName() == null || userData.getName().isBlank()) {
            throw new BadRequestException("Name is required");
        }

        if (userData.getAge() == null) {
            throw new BadRequestException("Age is required");
        }

        userRepository.create(userData);

        return userData;
    }

    public User update(UUID id, User userPatch) {
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException(id);
        }

        if (userPatch.getName() == null && userPatch.getAge() == null) {
            throw new BadRequestException("Name or Age is required");
        }

        User toBeUpdate = userRepository.findById(id);

        if (userPatch.getName() != null) {
            if (userPatch.getName().isBlank()) {
                throw new BadRequestException("Name cannot be blank");
            }
            toBeUpdate.setName(userPatch.getName());
        }

        if (userPatch.getAge() != null) {
            toBeUpdate.setAge(userPatch.getAge());
        }

        userRepository.save(toBeUpdate);

        return toBeUpdate;
    }

    public void deleteById(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException(id);
        }

        userRepository.deleteById(id);
    }
}
