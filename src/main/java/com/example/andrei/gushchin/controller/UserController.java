package com.example.andrei.gushchin.controller;

import com.example.andrei.gushchin.dto.CreateUserRequest;
import com.example.andrei.gushchin.dto.UpdateUserRequest;
import com.example.andrei.gushchin.dto.UserResponse;
import com.example.andrei.gushchin.mapper.UserMapper;
import com.example.andrei.gushchin.model.UserEntity;
import com.example.andrei.gushchin.service.UserService;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class UserController {
    private final UserService userService;

    @GetMapping("/users")
    public List<UserResponse> findAll() {
        return userService.findAll().stream().map(UserMapper::toResponse).toList();
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable UUID id) {
        UserEntity userEntity = userService.findById(id);

        return ResponseEntity.ok().body(UserMapper.toResponse(userEntity));
    }

    @PostMapping("/users")
    public ResponseEntity<UserResponse> createUser(@RequestBody CreateUserRequest createUserRequest) {
        UserEntity userEntity = userService.create(createUserRequest);
        UserResponse response = UserMapper.toResponse(userEntity);

        return ResponseEntity.created(URI.create("/api/v1/users/" + response.id()))
                .body(response);
    }

    @PatchMapping("/users/{id}")
    public ResponseEntity<UserResponse> update(
            @PathVariable UUID id, @RequestBody UpdateUserRequest updateUserRequest) {
        UserEntity userEntity = userService.update(id, updateUserRequest);

        return ResponseEntity.ok(UserMapper.toResponse(userEntity));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable UUID id) {
        userService.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}
