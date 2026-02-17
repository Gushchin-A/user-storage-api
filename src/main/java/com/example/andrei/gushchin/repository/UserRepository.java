package com.example.andrei.gushchin.repository;

import com.example.andrei.gushchin.model.User;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {
    private final Map<UUID, User> storage = new ConcurrentHashMap<>();

    public List<User> findAll() {
        return new ArrayList<>(storage.values());
    }

    public User findById(UUID id) {
        return storage.get(id);
    }

    public boolean existsById(UUID id) {
        return storage.containsKey(id);
    }

    public void create(User user) {
        UUID id = UUID.randomUUID();
        user.setId(id);
        storage.put(id, user);
    }

    public void save(User user) {
        storage.put(user.getId(), user);
    }

    public void deleteById(UUID id) {
        storage.remove(id);
    }
}
