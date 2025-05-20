package com.example.trajeco.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.trajeco.entity.User;

public interface UserRepository extends JpaRepository<User, String> {
    // Additional query methods can be added here
    Optional<User> findByEmail(String email);
}
