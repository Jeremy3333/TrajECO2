package com.example.trajeco.repository;

import com.example.trajeco.entity.Journey;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JourneyRepository extends JpaRepository<Journey, Long> {
    // Additional query methods can be added here
    List<Journey> findByUserLogin(String userLogin);
}