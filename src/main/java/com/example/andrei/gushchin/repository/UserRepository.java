package com.example.andrei.gushchin.repository;

import com.example.andrei.gushchin.entity.User;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, UUID> {

    List<User> findAllByIsDeletedFalse();

    Optional<User> findByIdAndIsDeletedFalse(UUID id);
}
