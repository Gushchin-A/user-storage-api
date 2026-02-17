package com.example.andrei.gushchin.exception;

import java.io.Serial;
import java.util.UUID;

public class UserNotFoundException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    public UserNotFoundException(UUID id) {
        super("There is no user with this ID: " + id);
    }
}
