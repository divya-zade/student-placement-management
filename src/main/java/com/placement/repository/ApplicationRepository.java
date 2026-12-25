package com.placement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.placement.entity.Application;

public interface ApplicationRepository
        extends JpaRepository<Application, Long> {

    List<Application> findByStudentId(Long studentId);

    List<Application> findByJobId(Long jobId);

    List<Application> findByApplicationStatus(String status);

    boolean existsByStudentIdAndJobId(Long studentId, Long jobId);
    
    List<Application> findByJobCompanyId(Long companyId);
}