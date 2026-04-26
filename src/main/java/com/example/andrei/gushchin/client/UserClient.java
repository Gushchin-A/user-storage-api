package com.example.andrei.gushchin.client;

import com.example.andrei.gushchin.client.dto.UpdateUserClientRequest;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.service.annotation.DeleteExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PutExchange;

@HttpExchange("/users")
public interface UserClient {

    @PutExchange("/{id}")
    void updateUser(
            @PathVariable Integer id,
            @RequestHeader("X-Idempotency-Key") String requestId,
            @RequestBody UpdateUserClientRequest request);

    @DeleteExchange("/{id}")
    void deleteUser(@PathVariable Integer id, @RequestHeader("X-Idempotency-Key") String requestId);
}
