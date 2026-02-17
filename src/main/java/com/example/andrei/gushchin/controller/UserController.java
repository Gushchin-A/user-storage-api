package com.example.andrei.gushchin.controller;

import com.example.andrei.gushchin.dto.UserCreateRequest;
import com.example.andrei.gushchin.dto.UserResponse;
import com.example.andrei.gushchin.dto.UserUpdateRequest;
import com.example.andrei.gushchin.model.User;
import com.example.andrei.gushchin.service.UserService;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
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
@RequestMapping("/api")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> findAll() {
        List<User> src = userService.findAll();
        List<UserResponse> dst = new ArrayList<>();

        for (User user : src) {
            dst.add(toResponse(user));
        }

        return ResponseEntity.ok(dst);
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserResponse> findById(@PathVariable UUID id) {
        User user = userService.findById(id);

        return ResponseEntity.ok().body(toResponse(user));
    }

    @PostMapping("/users")
    public ResponseEntity<UserResponse> create(@RequestBody UserCreateRequest userCreateRequest) {
        User toBeCreated = new User();
        toBeCreated.setName(userCreateRequest.name());
        toBeCreated.setAge(userCreateRequest.age());

        User user = userService.create(toBeCreated);
        UserResponse response = toResponse(user);

        return ResponseEntity.created(URI.create("/api/users/" + response.id())).body(response);
    }

    @PatchMapping("/users/{id}")
    public ResponseEntity<UserResponse> update(
            @PathVariable UUID id, @RequestBody UserUpdateRequest userUpdateRequest) {
        User userPatch = new User();
        userPatch.setName(userUpdateRequest.name());
        userPatch.setAge(userUpdateRequest.age());

        User user = userService.update(id, userPatch);

        return ResponseEntity.ok(toResponse(user));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable UUID id) {
        userService.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getAge());
    }
}
