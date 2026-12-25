package com.placement.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.placement.entity.PlacementHistory;

public interface PlacementHistoryRepository
        extends JpaRepository<PlacementHistory, Long> {

    List<PlacementHistory> findByPlacementStatus(String status);

    Optional<PlacementHistory> findByApplicationId(Long applicationId);

    boolean existsByApplicationId(Long applicationId);
    
    List<PlacementHistory> findByApplicationStudentId(Long studentId);
}