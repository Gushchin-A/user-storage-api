package com.example.andrei.gushchin.repository;

import com.example.andrei.gushchin.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    List<User> findAllByDeleteFalse();

    Optional<User> findByIdAndDeleteFalse(Long id);
}
