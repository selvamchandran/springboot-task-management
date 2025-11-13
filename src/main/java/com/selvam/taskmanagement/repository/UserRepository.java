package com.selvam.taskmanagement.repository;

import com.selvam.taskmanagement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String username);

    Optional<User> findByRefreshToken(String refreshToken);

    boolean existsByEmail(String email);
}
