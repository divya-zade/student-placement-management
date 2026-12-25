package com.placement.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.placement.entity.StudentNotificationPreference;

public interface StudentNotificationPreferenceRepository
        extends JpaRepository<StudentNotificationPreference, Long> {

    Optional<StudentNotificationPreference> findByStudentId(Long studentId);
}