package com.samar.taskmanagement.repositories;

import com.samar.taskmanagement.domain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);

    List<User> findAllByIsEmailVerifiedFalseAndCreatedAtBefore(LocalDateTime cutoff);
}
