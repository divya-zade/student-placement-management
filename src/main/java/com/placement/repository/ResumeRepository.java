package com.placement.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.placement.entity.Resume;

public interface ResumeRepository extends JpaRepository<Resume, Long> {

    List<Resume> findByStudentId(Long studentId);

    Optional<Resume> findTopByStudent_IdOrderByUploadedAtDesc(Long studentId);
}