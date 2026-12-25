package com.placement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.placement.entity.Education;

public interface EducationRepository
        extends JpaRepository<Education, Long> {

    List<Education> findByStudentId(Long studentId);
}