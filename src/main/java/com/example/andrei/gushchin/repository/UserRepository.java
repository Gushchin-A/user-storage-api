package com.example.andrei.gushchin.repository;

import com.example.andrei.gushchin.model.UserEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<UserEntity, UUID> {}
