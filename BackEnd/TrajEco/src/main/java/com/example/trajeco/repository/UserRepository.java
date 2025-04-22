package com.example.trajeco.repository;

import com.example.trajeco.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, String> {
    // Additional query methods can be added here
}