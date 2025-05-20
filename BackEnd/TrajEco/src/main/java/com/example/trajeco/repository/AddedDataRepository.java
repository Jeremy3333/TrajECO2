package com.example.trajeco.repository;

import com.example.trajeco.entity.AddedData;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AddedDataRepository extends JpaRepository<AddedData, Long> {
    // Additional query methods can be added here
}