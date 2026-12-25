package com.placement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.placement.entity.Job;

public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByJobStatus(String jobStatus);

    List<Job> findByCompanyId(Long companyId);

    List<Job> findByJobTitleContainingIgnoreCase(String jobTitle);
    
    boolean existsByExternalApplyUrl(String externalApplyUrl);
}